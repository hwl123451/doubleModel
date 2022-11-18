package com.boe.epd.scp.infrastructure.authorization;

import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.repository.RequestHeader;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 权限校验AOP
 * @author: caoxuhao
 * @Date: 2021/2/23 9:58
 */
@ConditionalOnClass(HttpServletRequest.class)
@Component
@Aspect
public class PrivilegeAdvisor {

    private static final String ERROR_MSG = "权限校验失败";

    @Autowired(required = false)
    private HttpServletRequest request;

    //权限列表缓存 key:类全限定名.方法名  value:权限
    private final static Map<String, List<Integer>> dataCache = new ConcurrentHashMap<>();
    //忽略列表缓存（针对加了@PrivilegeCheck注解，没有配置权限需求的直接忽略）
    private final static Set<String> ignoreCache = Sets.newConcurrentHashSet();

    /**
     * 进来一定类或方法上有@PrivilegeCheck注解
     */
    @Around("@within(com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck) || @annotation(com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        /**
         * 由于角色设计漏洞，现在放行所有角色控制的接口
         */
        if(1==1){
            return joinPoint.proceed();
        }

        //获取方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        String cacheName = getCacheName(method);

        if(ignoreCache.contains(cacheName)){
            //忽略列表中的方法，不需要权限校验
            return joinPoint.proceed();
        }

        List<Integer> needRoleTypes;

        if(dataCache.containsKey(cacheName)){
            List<Integer> needRoleTypesCache = dataCache.get(cacheName);
            if(CollectionUtils.isEmpty(needRoleTypesCache)){
                //空的权限要求，不需要校验,理论上不存在
                ignoreCache.add(cacheName);
                dataCache.remove(cacheName);
                return joinPoint.proceed();
            }else{
                //有权限要求
                needRoleTypes = needRoleTypesCache;
            }
        }else{
            //没有缓存，要解析

            //获取方法上的权限注解
            PrivilegeCheck privilegeCheck = AnnotationUtils.findAnnotation(method, PrivilegeCheck.class);
            if (privilegeCheck == null) {
                //获取类上的注解
                Class<?> declaringClass = method.getDeclaringClass();
                privilegeCheck = AnnotationUtils.findAnnotation(declaringClass, PrivilegeCheck.class);

//                if(privilegeCheck == null) {
                    //不需要权限校验
//                    ignoreCache.add(cacheName);
//                    return joinPoint.proceed();
//                }
            }

            //需要的权限
            int[] needRoleTypesArr = privilegeCheck.roleTypes();
            if(needRoleTypesArr == null || needRoleTypesArr.length == 0){
                //不需要权限校验
                ignoreCache.add(cacheName);
                return joinPoint.proceed();
            }else{
                //添加到数据缓存
                needRoleTypes = new ArrayList<>(needRoleTypesArr.length);
                for (int needRoleType : needRoleTypesArr) {
                    needRoleTypes.add(needRoleType);
                }
                dataCache.put(cacheName, needRoleTypes);
            }
        }

        //传入的权限
        String reqHeader = request.getHeader("reqHeader");
        if(StringUtils.isEmpty(reqHeader)){
            return getFailReturnData(method, ERROR_MSG);
        }

        String result = URLDecoder.decode(reqHeader, "utf-8");
        RequestHeader requestHeader = JSONObject.parseObject(result, RequestHeader.class);
        if(requestHeader == null){
            return getFailReturnData(method, ERROR_MSG);
        }

        List<Integer> thisRoleTypes = Lists.newArrayList(requestHeader.getRoleId());
        if(CollectionUtils.isEmpty(thisRoleTypes)){
            return getFailReturnData(method, ERROR_MSG);
        }

        /**
         * TODO 正式服要删除这个
         * 测试时root开放所有权限
         */
        if(thisRoleTypes.contains(SysRoleEnum.ROOT)) {
            return joinPoint.proceed();
        }

        //校验权限
        //或的关系
        for (Integer needRoleType : needRoleTypes) {
            if(thisRoleTypes.contains(needRoleType)){
                //权限校验通过
                return joinPoint.proceed();
            }
        }

        //且的关系
//        if(thisRoleTypes.containsAll(Arrays.stream(needRoleTypes).boxed().collect(Collectors.toList()))){
//            //权限校验通过
//            return joinPoint.proceed();
//        }

        return getFailReturnData(method, ERROR_MSG);
    }

    private Object getFailReturnData(Method method, String msg){
        Class<?> returnType = method.getReturnType();
        if(returnType == ResultBody.class){
            return ResultBody.failed(msg);
        }else{
            return null;
        }
    }

    private String getCacheName(Method method){
        String clzFullName = method.getDeclaringClass().getName();
        String functionName = method.getName();
        return new StringBuilder(clzFullName).append(".").append(functionName).toString();
    }
}
