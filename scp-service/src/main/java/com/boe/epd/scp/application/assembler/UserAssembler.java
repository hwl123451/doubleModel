package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.application.criteria.PersonalSettingCriteria;
import com.boe.epd.scp.application.criteria.UserCriteria;
import com.boe.epd.scp.interfaces.rest.dto.UserBindingDto;
import com.boe.epd.scp.interfaces.rest.dto.UserDto;
import com.boe.epd.scp.interfaces.rest.dto.UserLoginDto;
import com.boe.epd.scp.repository.bo.user.UserBindingBo;
import com.boe.epd.scp.repository.bo.user.UserBo;
import com.boe.epd.scp.repository.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/26 13:27
 */
@Mapper(componentModel = "spring")
public interface UserAssembler {

    UserAssembler INSTANCE = Mappers.getMapper(UserAssembler.class);

    @Mappings({
            @Mapping(target = "roleName",
                    expression = "java(com.boe.epd.scp.repository.enums.SysRoleEnum.getRoleName(entity.getRoleId()))"),
    })
    UserDto convert2Dto(UserEntity entity);

    UserEntity convert2Entity(UserCriteria criteria);

    UserEntity convertCriteriaToEntity(PersonalSettingCriteria criteria);

    List<UserEntity> convert2Entities(List<UserCriteria> criteriaList);

    @Mappings({
            @Mapping(target = "roleName",
                    expression = "java(com.boe.epd.scp.repository.enums.SysRoleEnum.getRoleName(entity.getRoleId()))"),
    })
    UserLoginDto convert2UserLoginDto(UserEntity entity);

    @Mappings({
            @Mapping(target = "roleName",
                    expression = "java(com.boe.epd.scp.repository.enums.SysRoleEnum.getRoleName(bo.getRoleId()))"),
    })
    UserDto convert2Dto(UserBo bo);

    List<UserDto> convert2Dtos(List<UserBo> bos);

    UserBindingDto convert2BindingDto(UserBindingBo bo);

    List<UserBindingDto> convert2BindingDtos(List<UserBindingBo> bos);
}
