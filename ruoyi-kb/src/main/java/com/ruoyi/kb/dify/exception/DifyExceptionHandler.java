package com.ruoyi.kb.dify.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.ruoyi.common.core.domain.AjaxResult;

@RestControllerAdvice(basePackages = "com.ruoyi.kb")
public class DifyExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(DifyExceptionHandler.class);

    @ExceptionHandler(DifyException.class)
    public AjaxResult handleDifyException(DifyException e) {
        log.warn("Dify business error: {}", e.getMessage());
        return AjaxResult.error(e.getMessage());
    }
}
