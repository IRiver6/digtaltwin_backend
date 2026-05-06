package com.packaging.twin.exception;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.common.ResultUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 使用@RestControllerAdvice注解标注，用于捕获和处理全局异常
 * 使用@Slf4j注解集成日志功能，便于记录异常信息
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     * @param e 业务异常对象
     * @return 返回统一的错误响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public BaseResponse<?> businessExceptionHandler(BusinessException e) {
        // 记录业务异常的堆栈信息
        log.error("BusinessException", e);
        // 使用ResultUtils工具类返回错误码和错误信息
        return ResultUtils.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理运行时异常
     * @param e 运行时异常对象
     * @return 返回统一的系统错误响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    public BaseResponse<?> runtimeExceptionHandler(RuntimeException e) {
        // 记录运行时异常的堆栈信息
        log.error("RuntimeException", e);
        // 使用ResultUtils工具类返回系统错误码和固定错误信息
        return ResultUtils.error(ErrorCode.SYSTEM_ERROR, "系统错误");
    }
}
