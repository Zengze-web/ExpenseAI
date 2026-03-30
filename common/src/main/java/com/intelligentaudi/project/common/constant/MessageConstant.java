package com.intelligentaudi.project.common.constant;

public class MessageConstant {
    private MessageConstant() {
    }

    // 用户相关常量
    public static final String PASSWORD_ERROR = "密码错误";
    public static final String USER_ID_NOT_FOUND = "用户ID不能为空";
    public static final String USER_NOT_FOUND = "用户不存在";
    public static final String USERNAME_NOT_FOUND = "用户名不存在";
    public static final String PASSWORD_NOT_NULL = "密码不能为空";
    public static final String USERNAME_NOT_NULL = "用户名不能为空";
    public static final String USER_ALREADY_EXISTS = "用户名已经存在";
    public static final String USER_CREATE_SUCCESS = "用户创建成功";
    public static final String USER_UPDATE_SUCCESS = "用户更新成功";
    public static final String USER_DELETE_SUCCESS = "用户删除成功";
    public static final String USER_STATUS_UPDATE_SUCCESS = "用户状态更新成功";
    public static final String USER_NOT_LOGIN = "用户未登录";
    public static final String CURRENT_USER_UNRECOGNIZED = "无法识别当前用户";
    public static final String NO_PERMISSION_MODIFY_OTHER_USER = "无权限修改其他用户信息";
    public static final String NO_PERMISSION_VIEW_OTHER_USER = "无权限查看其他用户信息";
    public static final String ONLY_ADMIN_CAN_DELETE_USER = "仅管理员可删除用户";
    public static final String ONLY_ADMIN_CAN_UPDATE_USER_STATUS = "仅管理员可修改用户状态";

    // 报销相关常量
    public static final String EXPENSE_ID_NOT_NULL = "报销单ID不能为空";
    public static final String EXPENSE_CREATE_SUCCESS = "报销单创建成功";
    public static final String EXPENSE_UPDATE_SUCCESS = "报销单更新成功";
    public static final String EXPENSE_DELETE_SUCCESS = "报销单删除成功";
    public static final String EXPENSE_WITHDRAW_SUCCESS = "报销单撤回成功";
    public static final String EXPENSE_NOT_FOUND = "报销单不存在";
    public static final String EXPENSE_TITLE_NOT_NULL = "报销单标题不能为空";
    public static final String EXPENSE_AMOUNT_NOT_NULL = "报销金额不能为空";
    public static final String EXPENSE_AMOUNT_INVALID = "报销金额必须大于0";
    public static final String EXPENSE_TYPE_NOT_NULL = "报销类型不能为空";
    public static final String EXPENSE_WORKFLOW_NOT_NULL = "工作流不能为空";
    public static final String EXPENSE_REQUEST_NOT_NULL = "报销申请不能为空";
    public static final String EXPENSE_CATEGORY_NOT_NULL = "请选择报销种类";
    public static final String EXPENSE_DESCRIPTION_NOT_NULL = "请填写详情事由描述";
    public static final String EXPENSE_DETAIL_NOT_EMPTY = "请至少填写一条费用明细";
    public static final String EXPENSE_DETAIL_TYPE_NOT_NULL = "费用明细必须填写费用类型";
    public static final String EXPENSE_DETAIL_AMOUNT_INVALID = "费用明细金额必须大于 0";
    public static final String EXPENSE_DETAIL_DATE_NOT_NULL = "费用明细必须填写发生日期";
    public static final String EXPENSE_DETAIL_DATE_FORMAT_INVALID = "费用明细日期格式必须为 yyyy-MM-dd";
    public static final String EXPENSE_TOTAL_AMOUNT_INVALID = "报销总金额必须大于 0";
    public static final String EXPENSE_TOTAL_AMOUNT_MISMATCH = "报销总金额必须与明细汇总一致";
    public static final String EXPENSE_STATUS_INVALID_FOR_UPDATE = "只有草稿状态的报销单可以更新";
    public static final String EXPENSE_STATUS_INVALID_FOR_DELETE = "只有草稿状态的报销单可以删除";
    public static final String EXPENSE_STATUS_INVALID_FOR_WITHDRAW = "只有待审批或审批中的报销单可以撤回";
    public static final String EXPENSE_STATUS_INVALID_FOR_APPROVAL = "报销单状态错误，无法审批";
    public static final String EXPENSE_PERMISSION_DENIED = "无权操作其他用户的报销单";
    public static final String EXPENSE_MATCH_WORKFLOW_NOT_FOUND = "当前单据未匹配到审批流程，请联系管理员";
    public static final String EXPENSE_MATCH_WORKFLOW_INVALID = "已匹配到规则，但对应流程不存在或未启用，请联系管理员";
    public static final String EXPENSE_MATCH_WORKFLOW_MESSAGE_PREFIX = "系统已自动匹配审批流程：";

    // 审批相关常量
    public static final String APPROVAL_PROCESS_SUCCESS = "审批处理成功";
    public static final String APPROVAL_NOT_FOUND = "审批记录不存在";
    public static final String APPROVAL_STATUS_NOT_NULL = "审批状态不能为空";
    public static final String APPROVAL_COMMENT_NOT_NULL = "审批意见不能为空";
    public static final String APPROVAL_ALREADY_PROCESSED = "该报销单已经审批过";
    public static final String USER_IS_NOT_CURRENT_APPROVER = "您不是当前审批人";
    public static final String APPROVER_NOT_FOUND = "审批人不存在";
    public static final String APPROVAL_PROCESS_FAILED = "审批处理失败";
    public static final String APPROVAL_RESULT_INVALID = "审批结果不合法";

    // 工作流相关常量
    public static final String WORKFLOW_CREATE_SUCCESS = "工作流创建成功";
    public static final String WORKFLOW_UPDATE_SUCCESS = "工作流更新成功";
    public static final String WORKFLOW_DELETE_SUCCESS = "工作流删除成功";
    public static final String WORKFLOW_STATUS_UPDATE_SUCCESS = "工作流状态更新成功";
    public static final String WORKFLOW_NOT_FOUND = "工作流不存在";
    public static final String WORKFLOW_NAME_NOT_NULL = "工作流名称不能为空";
    public static final String WORKFLOW_TYPE_NOT_NULL = "工作流类型不能为空";
    public static final String WORKFLOW_STATUS_INVALID = "工作流状态无效";
    public static final String WORKFLOW_NAME_ALREADY_EXISTS = "工作流名称已存在";
    public static final String WORKFLOW_HAS_RUNNING_INSTANCES = "该工作流存在运行中的实例，无法删除";
    public static final String WORKFLOW_REFERENCED_BY_EXPENSE = "该工作流已被报销单引用，无法删除";
    public static final String WORKFLOW_STATUS_VALUE_INVALID = "状态值不合法，应为 0（禁用）或 1（启用）";
    public static final String WORKFLOW_INSTANCE_NOT_FOUND = "工作流实例不存在";
    public static final String WORKFLOW_INSTANCE_ALREADY_EXISTS = "该业务对象已存在工作流实例";
    public static final String WORKFLOW_INSTANCE_STATUS_INVALID_FOR_PROCESS = "工作流实例状态错误，无法处理任务";
    public static final String WORKFLOW_INSTANCE_STATUS_INVALID_FOR_TERMINATE = "工作流实例状态错误，无法终止";
    public static final String WORKFLOW_NODE_NOT_CONFIGURED = "工作流未配置审批节点";
    public static final String CURRENT_NODE_NOT_TASK_NODE = "当前节点不是任务节点";
    public static final String FIRST_APPROVER_NOT_FOUND = "无法确定第一个审批人";
    public static final String NEXT_APPROVER_NOT_FOUND = "无法确定下一审批人";
    public static final String NEXT_APPROVER_NOT_EXISTS = "下一审批人不存在";
    public static final String UNSUPPORTED_APPROVER_TYPE_PREFIX = "不支持的审批人类型: ";

    // 工作流节点相关常量
    public static final String WORKFLOW_NODE_ADD_SUCCESS = "审批节点添加成功";
    public static final String WORKFLOW_NODE_UPDATE_SUCCESS = "审批节点更新成功";
    public static final String WORKFLOW_NODE_DELETE_SUCCESS = "审批节点删除成功";
    public static final String WORKFLOW_NODE_ORDER_ADJUST_SUCCESS = "节点顺序调整成功";
    public static final String WORKFLOW_NODE_NOT_FOUND = "审批节点不存在";
    public static final String WORKFLOW_NODE_NAME_NOT_NULL = "节点名称不能为空";
    public static final String WORKFLOW_NODE_APPROVER_NOT_NULL = "审批人不能为空";
    public static final String WORKFLOW_NODE_ORDER_NOT_NULL = "节点顺序不能为空";
    public static final String WORKFLOW_NODE_NOT_BELONG_TO_WORKFLOW_PREFIX = "节点不属于指定的工作流: ";

    // 部门相关常量
    public static final String DEPARTMENT_CREATE_SUCCESS = "部门创建成功";
    public static final String DEPARTMENT_UPDATE_SUCCESS = "部门更新成功";
    public static final String DEPARTMENT_DELETE_SUCCESS = "部门删除成功";
    public static final String DEPARTMENT_NOT_FOUND = "部门不存在";
    public static final String DEPARTMENT_NAME_NOT_NULL = "部门名称不能为空";
    public static final String DEPARTMENT_ALREADY_EXISTS = "部门已经存在";
    public static final String DEPARTMENT_HAS_CHILDREN = "该部门下存在子部门，无法删除";
    public static final String DEPARTMENT_HAS_USERS = "该部门下存在用户，无法删除";
    public static final String DEPARTMENT_REFERENCED_BY_EXPENSE = "该部门已被报销单引用，无法删除";

    // 工作流匹配规则相关常量
    public static final String WORKFLOW_MATCH_RULE_NOT_FOUND = "工作流匹配规则不存在";
    public static final String WORKFLOW_MATCH_RULE_NOT_NULL = "工作流匹配规则不能为空";
    public static final String WORKFLOW_MATCH_RULE_WORKFLOW_NOT_NULL = "请关联审批流程";
    public static final String WORKFLOW_MATCH_RULE_WORKFLOW_NOT_FOUND = "关联的审批流程不存在";
    public static final String WORKFLOW_MATCH_RULE_WORKFLOW_DISABLED = "请关联启用中的审批流程";
    public static final String WORKFLOW_MATCH_RULE_NAME_NOT_NULL = "规则名称不能为空";
    public static final String WORKFLOW_MATCH_RULE_NAME_EXISTS = "规则名称已存在";
    public static final String WORKFLOW_MATCH_RULE_AMOUNT_RANGE_INVALID = "最小金额不能大于最大金额";

    // RAG 相关常量
    public static final String RAG_UPLOAD_FILE_EMPTY = "upload file is empty";
    public static final String RAG_READ_UPLOAD_FILE_FAILED_PREFIX = "read upload file failed: ";
    public static final String RAG_SERVICE_FAILED_PREFIX = "rag service failed: ";
    public static final String RAG_SERVICE_UNAVAILABLE_PREFIX = "rag service unavailable: ";

    // 通用常量
    public static final String ALREADY_EXISTS = "已存在";
    public static final String CREATE_SUCCESS = "创建成功";
    public static final String UPDATE_SUCCESS = "更新成功";
    public static final String DELETE_SUCCESS = "删除成功";
    public static final String QUERY_SUCCESS = "查询成功";
    public static final String OPERATION_SUCCESS = "操作成功";
    public static final String OPERATION_FAIL = "操作失败";
    public static final String SYSTEM_ERROR = "系统错误";
    public static final String PARAMETER_ERROR = "参数错误";
    public static final String DATA_NOT_FOUND = "数据不存在";
    public static final String PERMISSION_DENIED = "权限不足";
    public static final String LOGIN_SUCCESS = "登录成功";
    public static final String LOGIN_FAIL = "登录失败";
    public static final String LOGOFF_SUCCESS = "注销成功";
    public static final String BUSINESS_OBJECT_NOT_FOUND = "业务对象不存在";
}
