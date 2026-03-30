package com.intelligentaudi.project.common.handler;

import com.intelligentaudi.project.common.dto.ResponseResult;
import com.intelligentaudi.project.common.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     */
    @ExceptionHandler(BaseException.class)
    public ResponseResult exceptionHandler(BaseException e) {
        log.error("业务异常: {}", e.getMessage());
        return ResponseResult.fail(e.getMessage());
    }

    /**
     * 处理运行时异常。
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseResult exceptionHandler(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        return ResponseResult.fail(e.getMessage());
    }

    /**
     * 处理未预期异常。
     */
    @ExceptionHandler(Exception.class)
    public ResponseResult exceptionHandler(Exception e) {
        log.error("未预期异常: {}", e.getMessage(), e);
        return ResponseResult.fail("系统异常: " + e.getMessage());
    }
}
