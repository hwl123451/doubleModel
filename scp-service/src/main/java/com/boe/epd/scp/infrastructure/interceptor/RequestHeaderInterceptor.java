package com.boe.epd.scp.infrastructure.interceptor;

import com.boe.epd.scp.device.broker.ap.RefreshCardPictureResultExtend;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.config.redis.RedisPrefix;
import com.boe.epd.scp.infrastructure.util.RedissionUtils;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.RequestHeader;
import com.boe.epd.scp.repository.entity.UserEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户信息拦截器
 */
@Slf4j
@Component
public class RequestHeaderInterceptor implements HandlerInterceptor {

    @Autowired
    private RedissionUtils redissionUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String token = request.getHeader("token");

        if (StringUtils.isBlank(token)) {
            throw new BusinessException(ResultCode.INVALID_TOKEN);
        }

        if (token.equals("3b36fd37-2599-4bc8-846f-c08111eccf4c")) {
            //app固定用户
            RequestHeader header = RequestHeader.builder()
                    .userId("003b57fcef27469b16592ba26bf569f8")
                    .userName("apptest")
                    .roleId(3)
                    .build();

            RequestHeaderContextHolder.set(header);
            return true;
        }

        String tokenKey = RedisPrefix.REDIS_USER_TOKEN + token;
        //log.error(RedisPrefix.REDIS_USER_TOKEN + token);

        //去除单点登录限制
        try {
            if (redissionUtils.isExist(tokenKey)) {
                UserEntity userInfoDetailBean = (UserEntity) redissionUtils.getRBucket(tokenKey).get();
                if(userInfoDetailBean == null){
                    //token过期。exist存在，但是取不出数据。可能是redis标记为删除，但是还没物理删除数据

                    throw new BusinessException(ResultCode.INVALID_TOKEN);
                }

//                String userKey = RedisPrefix.REDIS_USER_ID + userInfoDetailBean.getId();
//                if (redissionUtils.isExist(userKey)) {
//                    String realToken = (String) redissionUtils.getRBucket(userKey).get();

//                    if (token.equals(realToken)) {

                        //刷新token时间
                        redissionUtils.setRBucket(tokenKey, userInfoDetailBean, RedisPrefix.TOKEN_TIME_TO_LIVE, TimeUnit.SECONDS);
//                        redissionUtils.setRBucket(userKey, realToken, RedisPrefix.TOKEN_TIME_TO_LIVE, TimeUnit.MINUTES);

                        //直接将获取的值   赋值给  header
                        RequestHeader header = RequestHeader.builder()
                                .userId(userInfoDetailBean.getId())
                                .userName(userInfoDetailBean.getUsername())
                                .roleId(userInfoDetailBean.getRoleId())
                                .build();

                        RequestHeaderContextHolder.set(header);
//                    }else{
//                        throw new BusinessException(ResultCode.INVALID_TOKEN);
//                    }

                    return true;
//                }
            }
        } catch (Exception e) {
            log.error("token缓存异常 error:{}", ExceptionUtils.getStackTrace(e));
            throw new BusinessException(ResultCode.INVALID_TOKEN);
        }
       // log.error("啊实打实的");
        throw new BusinessException(ResultCode.INVALID_TOKEN);

    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                @Nullable Exception ex) throws Exception {
        // 每次必须移除当前的RequestHeader,不然会导致内存溢出
        if (null != RequestHeaderContextHolder.get()) {
            RequestHeaderContextHolder.remove();
        }
    }

}
