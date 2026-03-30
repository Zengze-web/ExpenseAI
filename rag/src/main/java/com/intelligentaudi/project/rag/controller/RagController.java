package com.intelligentaudi.project.rag.controller;

import com.intelligentaudi.project.rag.dto.RagQueryRequest;
import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.rag.service.RagGatewayService;
import com.intelligentaudi.project.system.service.UserService;
import com.intelligentaudi.project.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.Map;

/**
 * RAG 能力入口控制器。
 *
 * <p>负责知识问答、文档入库、文档删除和服务健康检查。</p>
 */
@RestController
@RequestMapping("/rag")
@Validated
public class RagController {

    @Autowired
    private RagGatewayService ragGatewayService;

    @Autowired
    private UserService userService;

    /**
     * 发起知识问答。
     *
     * @param request 问答请求参数
     * @return 问答结果
     */
    @PostMapping("/query")
    public ResponseResult<Map<String, Object>> query(@Valid @RequestBody RagQueryRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        String role = SecurityUtils.getCurrentRole();
        User user = userService.getUserById(userId);
        Long departmentId = user == null ? null : user.getDepartmentId();

        Map<String, Object> response = ragGatewayService.query(
                request.getQuestion(),
                request.getTopK(),
                userId,
                role,
                departmentId
        );
        return ResponseResult.success(response);
    }

    /**
     * 上传制度文档并写入知识库。
     *
     * @param file 文档文件
     * @param title 文档标题
     * @param docId 文档标识
     * @param roles 可访问角色
     * @param departments 可访问部门
     * @param overwrite 是否覆盖
     * @return 入库结果
     */
    @PostMapping("/ingest")
    public ResponseResult<Map<String, Object>> ingest(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "docId", required = false) String docId,
            @RequestParam(value = "roles", required = false) String roles,
            @RequestParam(value = "departments", required = false) String departments,
            @RequestParam(value = "overwrite", required = false) Boolean overwrite) {
        Map<String, Object> response = ragGatewayService.ingest(file, title, docId, roles, departments, overwrite);
        return ResponseResult.success(response);
    }

    /**
     * 删除知识库文档。
     *
     * @param docId 文档标识
     * @return 删除结果
     */
    @DeleteMapping("/doc/{docId}")
    public ResponseResult<Map<String, Object>> deleteDoc(@PathVariable String docId) {
        Map<String, Object> response = ragGatewayService.deleteDoc(docId);
        return ResponseResult.success(response);
    }

    /**
     * 检查 RAG 服务健康状态。
     *
     * @return 健康检查结果
     */
    @GetMapping("/health")
    public ResponseResult<Map<String, Object>> health() {
        Map<String, Object> response = ragGatewayService.health();
        return ResponseResult.success(response);
    }
}
