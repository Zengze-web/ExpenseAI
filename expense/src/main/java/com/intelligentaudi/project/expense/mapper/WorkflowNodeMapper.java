package com.intelligentaudi.project.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.intelligentaudi.project.expense.entity.WorkflowNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 审批节点Mapper接口
 */
@Mapper

public interface WorkflowNodeMapper extends BaseMapper<WorkflowNode> {
    
    /**
     * 根据工作流ID获取节点列表，按节点顺序排序
     */
    @Select("SELECT * FROM workflow_node WHERE workflow_id = #{workflowId} ORDER BY node_order ASC")
    List<WorkflowNode> selectByWorkflowId(@Param("workflowId") Long workflowId);
    
    /**
     * 根据工作流ID和节点顺序获取下一个节点
     */
    @Select("SELECT * FROM workflow_node WHERE workflow_id = #{workflowId} AND node_order > #{currentOrder} ORDER BY node_order ASC LIMIT 1")
    WorkflowNode selectNextNode(@Param("workflowId") Long workflowId, @Param("currentOrder") Integer currentOrder);
    
    /**
     * 获取工作流的第一个节点
     */
    @Select("SELECT * FROM workflow_node WHERE workflow_id = #{workflowId} ORDER BY node_order ASC LIMIT 1")
    WorkflowNode selectFirstNode(@Param("workflowId") Long workflowId);
    
}
