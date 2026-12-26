package com.etoak.handler;

import com.etoak.exception.ParamException;
import com.etoak.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理，避免向前端暴露异常堆栈。
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     */
    @ExceptionHandler
    public ResultVO<Void> handleBusiness(ParamException e) {
        // message  登录失败
        return ResultVO.failed(e.getMessage());
    }

    /**
     * 处理 Java Bean 校验异常
     */
    @ExceptionHandler
    public ResultVO<Void> handle(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        String message = e.getAllErrors().stream()
            .map(ObjectError::getDefaultMessage)
            .collect(Collectors.joining("；"));
        return ResultVO.failed(message);
    }

    /**
     * http 请求方法错误
     */
    @ExceptionHandler
    public ResultVO<Object> handle(HttpRequestMethodNotSupportedException e) {
        log.error(e.getMessage(), e);
        return ResultVO.failed("HTTP 请求方法错误！");
    }

    /**
     * 请求参数类型错误
     */
    @ExceptionHandler
    public ResultVO<Object> handle(HttpMediaTypeNotSupportedException e) {
        log.error(e.getMessage(), e);
        return ResultVO.failed("请求参数类型错误！");
    }

    /**
     * 其它异常。
     */
    @ExceptionHandler
    public ResultVO<Void> handleException(Exception e) {
        log.error(e.getMessage(), e);
        return ResultVO.failed();
    }
}