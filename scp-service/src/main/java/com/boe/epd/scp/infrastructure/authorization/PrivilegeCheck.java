package com.boe.epd.scp.infrastructure.authorization;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限校验注解
 * @author: caoxuhao
 * @Date: 2021/2/23 10:02
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PrivilegeCheck {

    /**需要校验的权限 或的关系*/
    @AliasFor("value")
    int[] roleTypes() default {};

    @AliasFor("roleTypes")
    int[] value() default {};
}
