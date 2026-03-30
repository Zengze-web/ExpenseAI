package com.intelligentaudi.project.rag.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Data
public class RagQueryRequest {

    @NotBlank(message = "问题不能为空")
    private String question;

    @Min(value = 1, message = "topK 至少为 1")
    @Max(value = 10, message = "topK 不能超过 10")
    private Integer topK = 5;
}
