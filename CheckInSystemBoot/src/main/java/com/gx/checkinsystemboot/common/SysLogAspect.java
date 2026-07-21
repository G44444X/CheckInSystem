package com.gx.checkinsystemboot.common;

import com.gx.checkinsystemboot.entity.SysLog;
import com.gx.checkinsystemboot.service.SysLogService;
import jakarta.annotation.Resource;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;

@Aspect
@Component
public class SysLogAspect {

    @Resource
    private SysLogService sysLogService;

    // 切点写全注解路径，区分实体
    @Around("@annotation(com.gx.checkinsystemboot.common.SysLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long begin = System.currentTimeMillis();
        Object result = point.proceed();
        long time = System.currentTimeMillis() - begin;

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        // 全类名指定注解，不会匹配到entity实体
        com.gx.checkinsystemboot.common.SysLog logAnno = method.getAnnotation(com.gx.checkinsystemboot.common.SysLog.class);

        // 实体对象，变量名区分开
        SysLog sysLogEntity = new SysLog();
        sysLogEntity.setModule(logAnno.module());
        sysLogEntity.setMethod(logAnno.operation());
        sysLogEntity.setParams(Arrays.toString(point.getArgs()));
        sysLogEntity.setResult(result == null ? "" : result.toString());
        sysLogEntity.setCostTime((int) time);
        sysLogEntity.setCreateTime(new Date());

        sysLogService.save(sysLogEntity);
        return result;
    }
}