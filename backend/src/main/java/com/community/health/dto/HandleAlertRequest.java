package com.community.health.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HandleAlertRequest {
    /** 已处置 / 已忽略 */
    @NotBlank(message = "请选择处置结果")
    private String status;
    private String handleRemark;
}
