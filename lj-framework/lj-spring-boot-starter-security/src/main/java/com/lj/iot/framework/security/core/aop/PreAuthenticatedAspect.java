package com.lj.iot.framework.security.core.aop;

import com.lj.iot.framework.common.exception.util.ServiceExceptionUtil;
import com.lj.iot.framework.security.core.annotations.PreAuthenticated;
import com.lj.iot.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import static com.lj.iot.framework.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;

@Aspect
@Slf4j
public class PreAuthenticatedAspect {

    @Around("@annotation(preAuthenticated)")
    public Object around(ProceedingJoinPoint joinPoint, PreAuthenticated preAuthenticated) throws Throwable {
//        if (SecurityFrameworkUtils.getLoginUser() == null) {
//            throw ServiceExceptionUtil.exception(UNAUTHORIZED);
//        }
        return joinPoint.proceed();
    }

}
