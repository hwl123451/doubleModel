package com.boe.epd.scp.infrastructure.authorization;

import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.AuthorizationMapper;
import com.google.common.collect.Lists;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 权限校验AOP
 * @author: caoxuhao
 * @Date: 2021/2/23 9:58
 */
@ConditionalOnClass(HttpServletRequest.class)
@Component
@Aspect
public class AuthorizationAdvisor {

    @Autowired
    private AuthorizationDomainService authorizationDomainService;

    /**
     * 进来一定类或方法上有@AuthorizationCheck注解
     */
    @Around("@within(com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck) || @annotation(com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        authorizationDomainService.setAuthorization();
        return joinPoint.proceed();
    }


}
