package com.intelligentaudi.project.expense.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.expense.entity.AuditLog;
import com.intelligentaudi.project.expense.entity.AuditResult;
import com.intelligentaudi.project.expense.entity.AuditRule;
import com.intelligentaudi.project.expense.entity.Expense;
import com.intelligentaudi.project.expense.entity.ExpenseDetail;
import com.intelligentaudi.project.expense.enums.AuditSeverityEnum;
import com.intelligentaudi.project.expense.enums.AuditStatusEnum;
import com.intelligentaudi.project.expense.enums.AuditSuggestionEnum;
import com.intelligentaudi.project.expense.enums.RiskLevelEnum;
import com.intelligentaudi.project.expense.mapper.AuditLogMapper;
import com.intelligentaudi.project.expense.mapper.AuditResultMapper;
import com.intelligentaudi.project.expense.mapper.AuditRuleMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseDetailMapper;
import com.intelligentaudi.project.expense.mapper.ExpenseMapper;
import com.intelligentaudi.project.expense.service.ExpenseAuditService;
import com.intelligentaudi.project.expense.utils.TextSimilarityUtils;
import com.intelligentaudi.project.expense.vo.AuditHitVO;
import com.intelligentaudi.project.expense.vo.AuditSummaryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
/**
 * 智能审核核心服务。
 *
 * <p>该服务在报销提交时执行确定性的审核逻辑，不依赖 AI 自由判断。
 * 审核结果由规则校验和轻量相似度检测共同生成，便于解释、复核和重复执行。</p>
 */
public class ExpenseAuditServiceImpl implements ExpenseAuditService {

    private static final String RULE_TOTAL_AMOUNT_LIMIT_BLOCK = "TOTAL_AMOUNT_LIMIT_BLOCK";
    private static final String RULE_EXPENSE_TIME_LIMIT_BLOCK = "EXPENSE_TIME_LIMIT_BLOCK";
    private static final String RULE_DETAIL_SUM_MATCH_BLOCK = "DETAIL_SUM_MATCH_BLOCK";
    private static final String RULE_EXPENSE_TYPE_LIMIT_BLOCK = "EXPENSE_TYPE_LIMIT_BLOCK";
    private static final String RULE_HIGH_AMOUNT_WARN = "HIGH_AMOUNT_WARN";
    private static final String RULE_DUPLICATE_EXPENSE_BLOCK = "DUPLICATE_EXPENSE_BLOCK";
    private static final String RULE_SIMILAR_EXPENSE_WARN = "SIMILAR_EXPENSE_WARN";

    @Autowired
    private ExpenseMapper expenseMapper;

    @Autowired
    private ExpenseDetailMapper expenseDetailMapper;

    @Autowired
    private AuditRuleMapper auditRuleMapper;

    @Autowired
    private AuditResultMapper auditResultMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public AuditSummaryVO auditOnSubmit(Long expenseId) {
        // 每个 evaluateXxx 方法只负责一个审核维度，
        // 最后再统一汇总成一个审核结论，供后续模块直接消费。
        Expense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_NOT_FOUND);
        }

        List<ExpenseDetail> details = getExpenseDetails(expenseId);
        Map<String, List<AuditRule>> rulesByCode = loadActiveRules()
                .stream()
                .collect(Collectors.groupingBy(AuditRule::getRuleCode));

        List<AuditHitVO> hits = new ArrayList<>();
        hits.addAll(evaluateTotalAmountRules(expense, rulesByCode));
        hits.addAll(evaluateTimeLimitRules(details, rulesByCode));
        hits.addAll(evaluateDetailSumRules(expense, details, rulesByCode));
        hits.addAll(evaluateExpenseTypeLimitRules(details, rulesByCode));
        hits.addAll(evaluateHighAmountRules(expense, rulesByCode));
        hits.addAll(evaluateSimilarityRules(expense, details, rulesByCode));

        AuditSummaryVO summary = buildSummary(hits);
        summary.setAuditBatchNo(generateAuditBatchNo());
        persistAuditSummary(expense, summary);
        persistAuditResults(expenseId, summary);
        persistAuditLog(expenseId, summary);
        return summary;
    }

    @Override
    public AuditSummaryVO getLatestAuditSummary(Long expenseId) {
        Expense expense = expenseMapper.selectById(expenseId);
        if (expense == null) {
            throw new RuntimeException(MessageConstant.EXPENSE_NOT_FOUND);
        }

        AuditSummaryVO summary = new AuditSummaryVO();
        summary.setAuditBatchNo(expense.getCurrentAuditBatchNo());
        summary.setAuditStatus(expense.getAuditStatus());
        summary.setRiskScore(expense.getRiskScore());
        summary.setRiskLevel(expense.getRiskLevel());
        summary.setSuggestion(expense.getAuditSuggestion());
        summary.setReasonsSummary(expense.getReasonsSummary());
        summary.setBlocked(expense.getAuditBlocked() != null && expense.getAuditBlocked() == 1);

        if (expense.getCurrentAuditBatchNo() == null || expense.getCurrentAuditBatchNo().trim().isEmpty()) {
            summary.setHits(new ArrayList<>());
            return summary;
        }

        LambdaQueryWrapper<AuditResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuditResult::getExpenseId, expenseId)
                .eq(AuditResult::getAuditBatchNo, expense.getCurrentAuditBatchNo())
                .orderByDesc(AuditResult::getScoreContribution)
                .orderByAsc(AuditResult::getId);
        List<AuditResult> results = auditResultMapper.selectList(wrapper);
        List<AuditHitVO> hits = results.stream().map(this::toHitVO).collect(Collectors.toList());
        summary.setHits(hits);
        return summary;
    }

    private List<AuditRule> loadActiveRules() {
        LambdaQueryWrapper<AuditRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuditRule::getStatus, 1)
                .orderByDesc(AuditRule::getPriority)
                .orderByAsc(AuditRule::getId);
        List<AuditRule> rules = auditRuleMapper.selectList(wrapper);

        List<AuditRule> invalidRules = rules.stream()
                .filter(rule -> rule.getRuleCode() == null || rule.getRuleCode().trim().isEmpty())
                .collect(Collectors.toList());
        if (!invalidRules.isEmpty()) {
            log.warn("检测到 {} 条启用中的审核规则缺少 ruleCode，已在本次审核中忽略: {}",
                    invalidRules.size(),
                    invalidRules.stream()
                            .map(rule -> rule.getId() + ":" + safeText(rule.getRuleName()))
                            .collect(Collectors.joining(", ")));
        }

        return rules.stream()
                .filter(rule -> rule.getRuleCode() != null && !rule.getRuleCode().trim().isEmpty())
                .collect(Collectors.toList());
    }

    private List<ExpenseDetail> getExpenseDetails(Long expenseId) {
        LambdaQueryWrapper<ExpenseDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseDetail::getExpenseId, expenseId)
                .orderByAsc(ExpenseDetail::getId);
        return expenseDetailMapper.selectList(wrapper);
    }

    private List<AuditHitVO> evaluateTotalAmountRules(Expense expense, Map<String, List<AuditRule>> rulesByCode) {
        List<AuditHitVO> hits = new ArrayList<>();
        for (AuditRule rule : rulesByCode.getOrDefault(RULE_TOTAL_AMOUNT_LIMIT_BLOCK, new ArrayList<>())) {
            if (expense.getTotalAmount() != null && rule.getThresholdValue() != null
                    && expense.getTotalAmount().compareTo(rule.getThresholdValue()) > 0) {
                hits.add(buildHit(rule,
                        "报销总金额 " + expense.getTotalAmount() + " 超过阈值 " + rule.getThresholdValue(),
                        null,
                        null,
                        buildEvidence("totalAmount", expense.getTotalAmount(), "threshold", rule.getThresholdValue())));
            }
        }
        return hits;
    }

    private List<AuditHitVO> evaluateTimeLimitRules(List<ExpenseDetail> details,
                                                    Map<String, List<AuditRule>> rulesByCode) {
        List<AuditHitVO> hits = new ArrayList<>();
        for (AuditRule rule : rulesByCode.getOrDefault(RULE_EXPENSE_TIME_LIMIT_BLOCK, new ArrayList<>())) {
            if (rule.getThresholdValue() == null) {
                continue;
            }
            long limitDays = rule.getThresholdValue().longValue();
            for (ExpenseDetail detail : details) {
                if (detail.getExpenseDate() == null) {
                    continue;
                }
                long days = Duration.between(detail.getExpenseDate(), LocalDateTime.now()).toDays();
                if (days > limitDays) {
                    hits.add(buildHit(rule,
                            "费用明细“" + safeText(detail.getExpenseType()) + "”已超过报销时效 " + limitDays + " 天",
                            null,
                            null,
                            buildEvidence("expenseType", detail.getExpenseType(), "expenseDate", detail.getExpenseDate(), "days", days)));
                }
            }
        }
        return hits;
    }

    private List<AuditHitVO> evaluateDetailSumRules(Expense expense,
                                                    List<ExpenseDetail> details,
                                                    Map<String, List<AuditRule>> rulesByCode) {
        List<AuditHitVO> hits = new ArrayList<>();
        BigDecimal detailSum = BigDecimal.ZERO;
        for (ExpenseDetail detail : details) {
            if (detail.getAmount() != null) {
                detailSum = detailSum.add(detail.getAmount());
            }
        }

        for (AuditRule rule : rulesByCode.getOrDefault(RULE_DETAIL_SUM_MATCH_BLOCK, new ArrayList<>())) {
            if (expense.getTotalAmount() != null && expense.getTotalAmount().compareTo(detailSum) != 0) {
                hits.add(buildHit(rule,
                        "报销总金额与费用明细汇总不一致",
                        null,
                        null,
                        buildEvidence("totalAmount", expense.getTotalAmount(), "detailSum", detailSum)));
            }
        }
        return hits;
    }

    private List<AuditHitVO> evaluateExpenseTypeLimitRules(List<ExpenseDetail> details,
                                                           Map<String, List<AuditRule>> rulesByCode) {
        List<AuditHitVO> hits = new ArrayList<>();
        for (AuditRule rule : rulesByCode.getOrDefault(RULE_EXPENSE_TYPE_LIMIT_BLOCK, new ArrayList<>())) {
            for (ExpenseDetail detail : details) {
                if (rule.getTargetValue() == null || rule.getThresholdValue() == null || detail.getAmount() == null) {
                    continue;
                }
                if (rule.getTargetValue().equalsIgnoreCase(safeText(detail.getExpenseType()))
                        && detail.getAmount().compareTo(rule.getThresholdValue()) > 0) {
                    hits.add(buildHit(rule,
                            safeText(detail.getExpenseType()) + " 单笔金额 " + detail.getAmount()
                                    + " 超过限额 " + rule.getThresholdValue(),
                            null,
                            null,
                            buildEvidence("expenseType", detail.getExpenseType(), "amount", detail.getAmount(), "threshold", rule.getThresholdValue())));
                }
            }
        }
        return hits;
    }

    private List<AuditHitVO> evaluateHighAmountRules(Expense expense, Map<String, List<AuditRule>> rulesByCode) {
        List<AuditHitVO> hits = new ArrayList<>();
        for (AuditRule rule : rulesByCode.getOrDefault(RULE_HIGH_AMOUNT_WARN, new ArrayList<>())) {
            if (expense.getTotalAmount() != null && rule.getThresholdValue() != null
                    && expense.getTotalAmount().compareTo(rule.getThresholdValue()) > 0) {
                hits.add(buildHit(rule,
                        "报销总金额达到高额预警阈值 " + rule.getThresholdValue(),
                        null,
                        null,
                        buildEvidence("totalAmount", expense.getTotalAmount(), "threshold", rule.getThresholdValue())));
            }
        }
        return hits;
    }

    // 相似度检测只比较“同一申请人 + 最近一段时间”的历史报销单，
    // 这样既符合业务场景，也能把查询成本控制住。
    private List<AuditHitVO> evaluateSimilarityRules(Expense expense,
                                                     List<ExpenseDetail> currentDetails,
                                                     Map<String, List<AuditRule>> rulesByCode) {
        List<AuditHitVO> hits = new ArrayList<>();
        AuditRule duplicateRule = getFirstRule(rulesByCode, RULE_DUPLICATE_EXPENSE_BLOCK);
        AuditRule similarRule = getFirstRule(rulesByCode, RULE_SIMILAR_EXPENSE_WARN);

        if (duplicateRule == null && similarRule == null) {
            return hits;
        }

        LambdaQueryWrapper<Expense> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Expense::getApplicantId, expense.getApplicantId())
                .ne(Expense::getId, expense.getId())
                .ge(Expense::getCreateTime, LocalDateTime.now().minusDays(90))
                .ne(Expense::getStatus, 5)
                .orderByDesc(Expense::getCreateTime)
                .last("LIMIT 20");
        List<Expense> candidates = expenseMapper.selectList(wrapper);
        if (candidates.isEmpty()) {
            return hits;
        }

        DuplicateCandidate bestCandidate = null;
        for (Expense candidate : candidates) {
            List<ExpenseDetail> candidateDetails = getExpenseDetails(candidate.getId());
            DuplicateCandidate currentCandidate = buildDuplicateCandidate(expense, currentDetails, candidate, candidateDetails);
            if (bestCandidate == null || currentCandidate.finalScore > bestCandidate.finalScore) {
                bestCandidate = currentCandidate;
            }
        }

        if (bestCandidate == null) {
            return hits;
        }

        if (duplicateRule != null && bestCandidate.finalScore >= 0.95D) {
            hits.add(buildHit(duplicateRule,
                    "检测到疑似重复报销，关联单据号：" + bestCandidate.expenseNo,
                    bestCandidate.expenseId,
                    bestCandidate.finalScore,
                    buildEvidence("relatedExpenseNo", bestCandidate.expenseNo,
                            "textSimilarity", bestCandidate.textSimilarity,
                            "amountSimilarity", bestCandidate.amountSimilarity,
                            "dateSimilarity", bestCandidate.dateSimilarity,
                            "typeSimilarity", bestCandidate.typeSimilarity,
                            "finalSimilarity", bestCandidate.finalScore)));
            return hits;
        }

        if (similarRule != null && bestCandidate.finalScore >= 0.80D) {
            hits.add(buildHit(similarRule,
                    "检测到相似异常报销，关联单据号：" + bestCandidate.expenseNo,
                    bestCandidate.expenseId,
                    bestCandidate.finalScore,
                    buildEvidence("relatedExpenseNo", bestCandidate.expenseNo,
                            "textSimilarity", bestCandidate.textSimilarity,
                            "amountSimilarity", bestCandidate.amountSimilarity,
                            "dateSimilarity", bestCandidate.dateSimilarity,
                            "typeSimilarity", bestCandidate.typeSimilarity,
                            "finalSimilarity", bestCandidate.finalScore)));
        }
        return hits;
    }

    private DuplicateCandidate buildDuplicateCandidate(Expense currentExpense,
                                                       List<ExpenseDetail> currentDetails,
                                                       Expense historyExpense,
                                                       List<ExpenseDetail> historyDetails) {
        DuplicateCandidate candidate = new DuplicateCandidate();
        candidate.expenseId = historyExpense.getId();
        candidate.expenseNo = historyExpense.getExpenseNo();
        candidate.textSimilarity = TextSimilarityUtils.cosineSimilarity(
                buildTextForSimilarity(currentExpense, currentDetails),
                buildTextForSimilarity(historyExpense, historyDetails));
        candidate.amountSimilarity = calculateAmountSimilarity(currentExpense.getTotalAmount(), historyExpense.getTotalAmount());
        candidate.dateSimilarity = calculateDateSimilarity(currentDetails, historyDetails);
        candidate.typeSimilarity = calculateTypeSimilarity(currentDetails, historyDetails);
        candidate.finalScore = candidate.textSimilarity * 0.5D
                + candidate.amountSimilarity * 0.2D
                + candidate.dateSimilarity * 0.15D
                + candidate.typeSimilarity * 0.15D;
        return candidate;
    }

    private String buildTextForSimilarity(Expense expense, List<ExpenseDetail> details) {
        StringBuilder builder = new StringBuilder();
        builder.append(safeText(expense.getCategoryName())).append(' ')
                .append(safeText(expense.getReason())).append(' ');
        for (ExpenseDetail detail : details) {
            builder.append(safeText(detail.getExpenseType())).append(' ')
                    .append(safeText(detail.getDescription())).append(' ');
        }
        return builder.toString();
    }

    private double calculateAmountSimilarity(BigDecimal left, BigDecimal right) {
        if (left == null || right == null || BigDecimal.ZERO.compareTo(left) == 0 && BigDecimal.ZERO.compareTo(right) == 0) {
            return 0D;
        }
        BigDecimal max = left.max(right);
        if (BigDecimal.ZERO.compareTo(max) == 0) {
            return 0D;
        }
        BigDecimal diff = left.subtract(right).abs();
        double score = 1D - diff.divide(max, 4, BigDecimal.ROUND_HALF_UP).doubleValue();
        return Math.max(0D, score);
    }

    private double calculateDateSimilarity(List<ExpenseDetail> currentDetails, List<ExpenseDetail> historyDetails) {
        LocalDate currentDate = extractMainDate(currentDetails);
        LocalDate historyDate = extractMainDate(historyDetails);
        if (currentDate == null || historyDate == null) {
            return 0D;
        }
        long diff = Math.abs(Duration.between(currentDate.atStartOfDay(), historyDate.atStartOfDay()).toDays());
        if (diff == 0) {
            return 1D;
        }
        return Math.max(0D, 1D - (diff / 30D));
    }

    private LocalDate extractMainDate(List<ExpenseDetail> details) {
        return details.stream()
                .map(ExpenseDetail::getExpenseDate)
                .filter(value -> value != null)
                .min(Comparator.naturalOrder())
                .map(LocalDateTime::toLocalDate)
                .orElse(null);
    }

    private double calculateTypeSimilarity(List<ExpenseDetail> currentDetails, List<ExpenseDetail> historyDetails) {
        Set<String> left = currentDetails.stream()
                .map(ExpenseDetail::getExpenseType)
                .filter(value -> value != null && !value.trim().isEmpty())
                .collect(Collectors.toCollection(HashSet::new));
        Set<String> right = historyDetails.stream()
                .map(ExpenseDetail::getExpenseType)
                .filter(value -> value != null && !value.trim().isEmpty())
                .collect(Collectors.toCollection(HashSet::new));
        if (left.isEmpty() || right.isEmpty()) {
            return 0D;
        }
        Set<String> union = new HashSet<>(left);
        union.addAll(right);
        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);
        return union.isEmpty() ? 0D : intersection.size() * 1D / union.size();
    }

    // 这里生成的是审核汇总结论，会被报销列表、流程匹配和审批页直接消费。
    private AuditSummaryVO buildSummary(List<AuditHitVO> hits) {
        AuditSummaryVO summary = new AuditSummaryVO();
        List<AuditHitVO> sortedHits = hits.stream()
                .sorted(Comparator.comparingInt((AuditHitVO hit) -> hit.getScoreContribution() == null ? 0 : hit.getScoreContribution()).reversed()
                        .thenComparing(AuditHitVO::getRuleCode, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
        summary.setHits(sortedHits);

        int riskScore = sortedHits.stream()
                .map(AuditHitVO::getScoreContribution)
                .filter(value -> value != null)
                .reduce(0, Integer::sum);
        riskScore = Math.min(riskScore, 100);
        summary.setRiskScore(riskScore);
        summary.setRiskLevel(RiskLevelEnum.fromScore(riskScore).name());

        boolean blocked = sortedHits.stream().anyMatch(hit -> AuditSeverityEnum.from(hit.getSeverity()) == AuditSeverityEnum.BLOCK);
        summary.setBlocked(blocked);
        if (blocked) {
            summary.setAuditStatus(AuditStatusEnum.BLOCKED.name());
            summary.setSuggestion(AuditSuggestionEnum.REJECT.name());
        } else if (!sortedHits.isEmpty()) {
            summary.setAuditStatus(AuditStatusEnum.WARN.name());
            summary.setSuggestion(riskScore >= 60 ? AuditSuggestionEnum.REVIEW.name() : AuditSuggestionEnum.PASS.name());
        } else {
            summary.setAuditStatus(AuditStatusEnum.PASS.name());
            summary.setSuggestion(AuditSuggestionEnum.PASS.name());
        }

        if (sortedHits.isEmpty()) {
            summary.setReasonsSummary("未命中智能审核风险规则");
        } else {
            summary.setReasonsSummary(sortedHits.stream()
                    .map(AuditHitVO::getMessage)
                    .filter(value -> value != null && !value.trim().isEmpty())
                    .limit(3)
                    .collect(Collectors.joining("；")));
        }
        return summary;
    }

    // 将审核汇总态回写到 expense，避免列表查询时每次重新聚合审核表。
    private void persistAuditSummary(Expense expense, AuditSummaryVO summary) {
        Expense updateExpense = new Expense();
        updateExpense.setId(expense.getId());
        updateExpense.setCurrentAuditBatchNo(summary.getAuditBatchNo());
        updateExpense.setAuditStatus(summary.getAuditStatus());
        updateExpense.setRiskScore(summary.getRiskScore());
        updateExpense.setRiskLevel(summary.getRiskLevel());
        updateExpense.setAuditSuggestion(summary.getSuggestion());
        updateExpense.setAuditBlocked(summary.isBlocked() ? 1 : 0);
        updateExpense.setReasonsSummary(summary.getReasonsSummary());
        updateExpense.setLastAuditTime(LocalDateTime.now());
        expenseMapper.updateById(updateExpense);
    }

    // 每条命中规则单独写一条 audit_result，方便前端展示具体命中原因。
    private void persistAuditResults(Long expenseId, AuditSummaryVO summary) {
        for (AuditHitVO hit : summary.getHits()) {
            AuditResult result = new AuditResult();
            result.setExpenseId(expenseId);
            result.setRuleId(hit.getRuleId());
            result.setAuditBatchNo(summary.getAuditBatchNo());
            result.setRuleCode(hit.getRuleCode());
            result.setRuleName(hit.getRuleName());
            result.setSeverity(hit.getSeverity());
            result.setAuditResult(hit.getAuditResult());
            result.setScoreContribution(hit.getScoreContribution());
            result.setAuditMessage(hit.getMessage());
            result.setRelatedExpenseId(hit.getRelatedExpenseId());
            result.setSimilarityScore(hit.getSimilarityScore());
            result.setEvidenceJson(hit.getEvidenceJson());
            auditResultMapper.insert(result);
        }
    }

    // audit_log 记录的是本次审核批次的总留痕，
    // 更适合做时间线展示或后续人工复核入口。
    private void persistAuditLog(Long expenseId, AuditSummaryVO summary) {
        AuditLog auditLog = new AuditLog();
        auditLog.setExpenseId(expenseId);
        auditLog.setAuditBatchNo(summary.getAuditBatchNo());
        auditLog.setAuditType("AUTO_SUBMIT");
        auditLog.setAuditStatus(summary.getAuditStatus());
        auditLog.setRiskScore(summary.getRiskScore());
        auditLog.setRiskLevel(summary.getRiskLevel());
        auditLog.setSuggestion(summary.getSuggestion());
        auditLog.setReasonsSummary(summary.getReasonsSummary());
        auditLog.setAuditTime(LocalDateTime.now());
        auditLog.setAuditContent(summary.getReasonsSummary());
        auditLogMapper.insert(auditLog);
    }

    private AuditHitVO buildHit(AuditRule rule,
                                String message,
                                Long relatedExpenseId,
                                Double similarityScore,
                                String evidenceJson) {
        AuditHitVO hit = new AuditHitVO();
        hit.setRuleId(rule.getId());
        hit.setRuleCode(rule.getRuleCode());
        hit.setRuleName(rule.getRuleName());
        hit.setSeverity(rule.getSeverity());
        hit.setAuditResult(AuditSeverityEnum.from(rule.getSeverity()) == AuditSeverityEnum.BLOCK ? 2 : 3);
        hit.setScoreContribution(rule.getScoreValue() == null ? 0 : rule.getScoreValue());
        hit.setMessage(message);
        hit.setRelatedExpenseId(relatedExpenseId);
        hit.setSimilarityScore(similarityScore);
        hit.setEvidenceJson(evidenceJson);
        return hit;
    }

    // 命中证据统一收敛为 JSON 字符串，便于后续展示和排查。
    private String buildEvidence(Object... keyValues) {
        Map<String, Object> payload = new HashMap<>();
        for (int i = 0; i < keyValues.length - 1; i += 2) {
            payload.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            return payload.toString();
        }
    }

    private AuditRule getFirstRule(Map<String, List<AuditRule>> rulesByCode, String ruleCode) {
        List<AuditRule> rules = rulesByCode.get(ruleCode);
        if (rules == null || rules.isEmpty()) {
            return null;
        }
        return rules.get(0);
    }

    private String generateAuditBatchNo() {
        return "AUD" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
    }

    private AuditHitVO toHitVO(AuditResult result) {
        AuditHitVO hit = new AuditHitVO();
        hit.setRuleId(result.getRuleId());
        hit.setRuleCode(result.getRuleCode());
        hit.setRuleName(result.getRuleName());
        hit.setSeverity(result.getSeverity());
        hit.setAuditResult(result.getAuditResult());
        hit.setScoreContribution(result.getScoreContribution());
        hit.setMessage(result.getAuditMessage());
        hit.setRelatedExpenseId(result.getRelatedExpenseId());
        hit.setSimilarityScore(result.getSimilarityScore());
        hit.setEvidenceJson(result.getEvidenceJson());
        return hit;
    }

    private String safeText(String value) {
        return value == null ? "" : value.trim();
    }

    // 仅在一次相似度计算过程中使用的内部对象。
    private static class DuplicateCandidate {
        private Long expenseId;
        private String expenseNo;
        private double textSimilarity;
        private double amountSimilarity;
        private double dateSimilarity;
        private double typeSimilarity;
        private double finalScore;
    }
}
