package com.gx.checkinsystemboot.common;


import jakarta.validation.ConstraintViolationException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


/**
 * 全局异常处理器
 * @RestControllerAdvice 标识该类为全局异常处理类，作用于所有@RestController注解的接口
 * @Slf4j 用于打印异常日志，便于后期排查问题（依赖lombok）
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    // 1. 捕获参数校验异常（validation依赖触发的异常，如@NotNull、@Size等注解校验失败）
    @ExceptionHandler({
        MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class
    })
    public Result<Void> handlerValidationException(Exception e){
        String msg="参数校验失败";
        if(e instanceof MethodArgumentNotValidException){
            msg=((MethodArgumentNotValidException) e).getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof BindException) {
            msg=((BindException)e).getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof ConstraintViolationException) {
            msg=((ConstraintViolationException)e).getConstraintViolations().iterator().next().getMessage();
        }
        // 打印异常日志（仅后台可见，便于排查）
        log.error("参数校验异常：{}",msg,e);
        // 返回参数错误结果（状态码400，携带具体错误信息）
        return Result.fail(400,msg);
    }
    // 2. 捕获自定义异常（可根据项目需求扩展，如登录异常、权限异常等）
    @ExceptionHandler(CustomException.class)
    public Result<Void> handleCustomException(CustomException e){
        log.error("自定义异常：{}",e.getMessage());
        // 自定义异常可携带状态码和提示信息，直接返回
        return Result.fail(e.getCode(), e.getMessage());
    }
    // 3. 捕获全局异常（所有未手动捕获的异常，如空指针、数据库异常等）
    @ExceptionHandler(Exception.class)
    public Result<Void> handleGlobalException(Exception e) {
        // 打印完整异常堆栈，便于排查问题（后台日志）
        log.error("全局异常：", e);
        // 返回服务器异常结果（状态码500，提示信息统一，避免暴露敏感信息）
        return Result.error();
    }

    // 补充：自定义异常类（用于业务异常抛出，如“今日已打卡”“用户不存在”等）
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomException extends RuntimeException {
        /**
         * 异常状态码
         */
        private Integer code;
        /**
         * 异常提示信息
         */
        private String message;

        // 简化构造方法，快速抛出自定义异常（状态码默认400）
        public CustomException(String message) {
            this.code = 400;
            this.message = message;
        }
    }
}

