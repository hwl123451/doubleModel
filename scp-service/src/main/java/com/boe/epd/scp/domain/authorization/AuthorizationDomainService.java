package com.boe.epd.scp.domain.authorization;

import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.entity.IdNameEntity;
import com.boe.epd.scp.repository.entity.UserEntity;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.AuthorizationMapper;
import com.boe.epd.scp.repository.mapper.UserMapper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: caoxuhao
 * @Date: 2022/2/8 9:42
 */
@Service
public class AuthorizationDomainService {

    private final ThreadLocal<List<String>> authorizationList = new ThreadLocal<>();
    private final ThreadLocal<List<IdNameEntity>> authUserList = new ThreadLocal<>();
    @Autowired
    private AuthorizationMapper authorizationMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 获取权限
     *
     * @return null：root无需控制权限
     * 空列表：没有任何权限
     * 列表中的元素：要匹配各表中创建者id
     */
    public List<String> getAuthorization() {
        return authorizationList.get();
    }

    public List<IdNameEntity> getAuthUsers() {
        return authUserList.get();
    }

    public void setAuthorization() {
        List<IdNameEntity> list = doSetAuthorization();
        List<String> userIdList = null;
        if (CollectionUtils.isNotEmpty(list)) {
            userIdList = new ArrayList<>(list.size());
            for (IdNameEntity entity : list) {
                userIdList.add(entity.getId());
            }
        }
        authorizationList.set(userIdList);
        authUserList.set(list);
    }

    public List<String> getAuthUserIdsByUsername(String username) {
        List<IdNameEntity> authUsers = getAuthUsers();
        List<String> authUserIds = new ArrayList<>(1);
        if (RequestHeaderContextHolder.getRoleId() == SysRoleEnum.ROOT) {
            UserEntity entity = userMapper.selectByUsername(username);
            if (entity != null && StringUtils.isNotEmpty(entity.getId())) {
                authUserIds.add(entity.getId());
            }
        } else if (CollectionUtils.isNotEmpty(authUsers)) {
            for (IdNameEntity entity : authUsers) {
                if (entity.getName().equals(username)) {
                    authUserIds.add(entity.getId());
                    break;
                }
            }
        }
        return authUserIds;
    }

    /**
     * 获取权限
     *
     * @return null：root无需控制权限
     * 空列表：没有任何权限
     * 列表中的元素：要匹配各表中创建者id
     */
    private List<IdNameEntity> doSetAuthorization() {

        Integer roleId = RequestHeaderContextHolder.getRoleId();

        if (roleId == null) {
            throw new BusinessException(ResultCode.ROLE_ERROR);
        }

        if (roleId == SysRoleEnum.ROOT) {
            //root无需过滤
            return null;
        }

        String userId = RequestHeaderContextHolder.getUserId();
        String name=RequestHeaderContextHolder.getUserName();
        if (roleId == SysRoleEnum.PLATFORM_ADMIN || roleId == SysRoleEnum.NORMAL_ADMIN) {
//            List<String> children = authorizationMapper.selectByParentUserId(userId);
//            children.add(userId);
//            return children;
            List<IdNameEntity> list=authorizationMapper.selectUserIdNameByParentUserId(userId);
            if(!list.stream().map(IdNameEntity::getId).collect(Collectors.toList()).contains(userId)){
                list.add(IdNameEntity.builder().id(userId).name(name).build());
            }
            return list;
        }

        if (roleId == SysRoleEnum.NORMAL_USER) {
            String parentUserId = authorizationMapper.selectParentUserIdByUserId(userId);
            //List<String> children = authorizationMapper.selectByParentUserId(parentUserId);
            //children.add(parentUserId);
            //return children;
            List<IdNameEntity> list=authorizationMapper.selectUserIdNameByParentUserId(parentUserId);
            if(!list.stream().map(IdNameEntity::getId).collect(Collectors.toList()).contains(parentUserId)){
                list.add(IdNameEntity.builder().id(parentUserId).name("").build());
            }
            return list;
        }

        return Lists.newArrayListWithCapacity(0);
    }
}
