package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.UserAssembler;
import com.boe.epd.scp.application.criteria.PersonalSettingCriteria;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.util.RedissionUtils;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.entity.UserEntity;
import com.boe.epd.scp.repository.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * @author JessieLzx
 * @since  2022/2/8
 */
@Service
@Slf4j
public class PersonalSettingApplication {

    @Autowired
    private UserAssembler userAssembler;

    @Autowired
    private UserMapper userMapper;

    public Integer resetPersonalSetting(PersonalSettingCriteria criteria) {
        //原密码加密 + 判断原密码正确性
        UserEntity user = userMapper.selectUserByUsername(criteria.getUsername());
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        var bcryptPasswordEncoder = new BCryptPasswordEncoder();
        //验证输入的密码
        boolean success = bcryptPasswordEncoder.matches(criteria.getFormerPassword(), user.getPassword());
        if(!success){
            throw new BusinessException(ResultCode.USER_FORMER_PASSWORD_TYPED_WRONG);
        }
        //修改各种信息
        UserEntity userEntity = userMapper.selectByUsername(criteria.getUsername());
        if(userEntity == null){
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        //把前端传进来的参数赋值给entity
        UserEntity entity = userAssembler.convertCriteriaToEntity(criteria);
        entity.setId(userEntity.getId());
        String currentPassword = bcryptPasswordEncoder.encode(criteria.getCurrentPassword());
        entity.setPassword(currentPassword);
        return userMapper.personalSetting(entity);
    }
}
