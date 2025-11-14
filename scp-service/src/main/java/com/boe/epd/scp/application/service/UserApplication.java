package com.boe.epd.scp.application.service;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.assembler.UserAssembler;
import com.boe.epd.scp.application.criteria.LoginCriteria;
import com.boe.epd.scp.application.criteria.UserCriteria;
import com.boe.epd.scp.application.criteria.UserPageCriteria;
import com.boe.epd.scp.application.criteria.ValidateCodeCriteria;
import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.doorplatetemplate.service.DoorplateTemplateService;
import com.boe.epd.scp.domain.template.service.TemplateService;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.infrastructure.config.redis.RedisPrefix;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.Base64Utils;
import com.boe.epd.scp.infrastructure.util.RedissionUtils;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.UserBindingDto;
import com.boe.epd.scp.interfaces.rest.dto.UserDto;
import com.boe.epd.scp.interfaces.rest.dto.UserLoginDto;
import com.boe.epd.scp.repository.bo.ap.ApBo;
import com.boe.epd.scp.repository.bo.card.CardAllBo;
import com.boe.epd.scp.repository.bo.card.CardWithDualModeBO;
import com.boe.epd.scp.repository.bo.conference.DoorplateBo;
import com.boe.epd.scp.repository.bo.user.UserBindingBo;
import com.boe.epd.scp.repository.bo.user.UserBo;
import com.boe.epd.scp.repository.entity.AuthorizationEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.entity.UserEntity;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.CardQo;
import com.boe.epd.scp.repository.qo.UserQo;
import com.boe.epd.scp.repository.qo.WifiDeviceListQo;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
//import org.redisson.api.RBucket;
//import org.redisson.api.RLock;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/26 11:00
 */
@Service
@Slf4j
public class UserApplication {

    @Autowired
    private RedissionUtils redissionUtils;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AuthorizationMapper authorizationMapper;
    @Autowired
    private AuthorizationDomainService authorizationDomainService;
    @Autowired
    private DoorplateTemplateService doorplateTemplateService;
    @Autowired
    private Sequence sequence;
    @Autowired
    private TemplateService templateService;
    @Autowired
    private ConferenceRoomMapper conferenceRoomMapper;
    @Autowired
    private CardMapper cardMapper;
    @Autowired
    ApMapper apMapper;
    @Autowired
    ApBroker apBroker;
    @Autowired
    private DoorplateMapper doorplateMapper;
    @Autowired
    MeetingMapper meetingMapper;
    @Autowired
    TemplateMapper templateMapper;
    @Autowired
    MemberMapper memberMapper;
    @Autowired
    LocationMapper locationMapper;
    @Autowired
    DoorplateFlushMapper doorplateFlushMapper;
    @Autowired
    DoorplateTemplateMapper doorplateTemplateMapper;
    @Autowired
    PictureLibraryMapper pictureLibraryMapper;
    @Autowired
    private UploadConfig uploadConfig;

    private static String getRemortIP(HttpServletRequest request) {
        if (request.getHeader("x-forwarded-for") == null) {
            return request.getRemoteAddr();
        }
        return request.getHeader("x-forwarded-for");
    }

    public UserDto getByUsername(String username) {
        UserEntity entity = userMapper.selectByUsername(username);
        return UserAssembler.INSTANCE.convert2Dto(entity);
    }

    public List<String> checkExist(List<String> usernameList) {
        return userMapper.listByUsernameList(usernameList);
    }

    public UserDto getById(String id) {
        UserBo bo = userMapper.selectById(id);
        return UserAssembler.INSTANCE.convert2Dto(bo);
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer add(UserCriteria criteria) throws BusinessException {
        UserEntity entity = UserAssembler.INSTANCE.convert2Entity(criteria);
        addParameter(entity);
        //插入用户表
        int res = userMapper.insert(entity);

        //插入权限表
        addAuthorization(entity.getId(), entity.getRoleId());

        // 创建默认模板
        try {
            if (entity.getRoleId().equals(SysRoleEnum.NORMAL_ADMIN)) {
                templateService.copyCommonTemplates(entity.getId());
                doorplateTemplateService.copyCommonTemplates(entity.getId());
            }
        } catch (Exception ex) {
            log.error("copyCommonTemplates error", ex);
        }
        return res;
    }

    /**
     * 插入权限表
     */
    public void addAuthorization(String userId, Integer roleId) {

        //默认为普通管理员
        if (roleId == null) {
            roleId = SysRoleEnum.NORMAL_ADMIN;
        }
        //当前登录用户id
        //String parentId = RequestHeaderContextHolder.getUserId();
        String parentId = userId;
        authorizationMapper.insert(AuthorizationEntity.builder().userId(userId).parentUserId(parentId)
                .roleId(roleId).createTime(LocalDateTime.now()).build());
    }

    @Transactional(rollbackFor = Exception.class)
    public void addBatch(List<UserCriteria> criteriaList) {
        List<UserEntity> entities = UserAssembler.INSTANCE.convert2Entities(criteriaList);
        entities = entities.stream().map(this::addParameter).collect(Collectors.toList());
        userMapper.insertBatch(entities);
        //插入权限表
        addBatchAuthorization(entities);
        // 创建默认模板
        entities.forEach(entity -> {
            if (entity.getRoleId().equals(SysRoleEnum.NORMAL_ADMIN)) {
                try {
                    templateService.copyCommonTemplates(entity.getId());
                    doorplateTemplateService.copyCommonTemplates(entity.getId());
                } catch (Exception e) {
                    log.error("copyCommonTemplates error", e);
                }
            }
        });
    }


    /**
     * 插入权限表
     */
    @Transactional(rollbackFor = Exception.class)
    public void addBatchAuthorization(List<UserEntity> entities) {
        List<AuthorizationEntity> authorizations = new ArrayList<>();

        entities.forEach(entity -> {
            //默认为普通管理员
            if (entity.getRoleId() == null) {
                entity.setRoleId(SysRoleEnum.NORMAL_ADMIN);
            }
            //当前登录用户id
            String parentId = RequestHeaderContextHolder.getUserId();
            AuthorizationEntity authorizationEntity = AuthorizationEntity.builder()
                    .userId(entity.getId()).parentUserId(parentId)
                    .roleId(entity.getRoleId()).createTime(LocalDateTime.now()).build();
            authorizations.add(authorizationEntity);
        });

        authorizationMapper.insertBatch(authorizations);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean remove(String id) {
        String currentUserId = RequestHeaderContextHolder.getUserId();
        String userName = RequestHeaderContextHolder.getUserName();
        Integer roleId = RequestHeaderContextHolder.getRoleId();
        UserEntity delUser = userMapper.selectEntityById(id);
        log.info("用户：{},尝试删除用户：{}", userName, JSON.toJSONString(delUser));
        if (delUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        if (SysRoleEnum.ROOT != roleId) {
            String createById = delUser.getUserId();
            if (!id.equals(currentUserId) && !createById.equals(currentUserId)) {
                throw new BusinessException(ResultCode.USER_CANNOT_REMOVE);
            }
        }
        Integer delRoleId = delUser.getRoleId();
        /*
        删除平台管理员，解除绑定即可
         */
        if (SysRoleEnum.PLATFORM_ADMIN == delRoleId) {
            List<String> childIds = authorizationMapper.selectByParentUserId(id);
            if (!CollectionUtils.isEmpty(childIds)) {
                userMapper.resetParent(childIds);
            }
            if (userMapper.delete(id) > 0) {
                log.info("用户：{},删除用户成功：{}", userName, JSON.toJSONString(delUser));
                return true;
            }
            return false;
        }

        /*
        删除普通用户，删除账号即可
         */
        if (delRoleId == SysRoleEnum.NORMAL_USER) {
            return userMapper.delete(id) > 0;
        }

        if (delRoleId != SysRoleEnum.NORMAL_ADMIN) {
            throw new BusinessException(ResultCode.USER_CANNOT_REMOVE);
        }

        /*
        删除普通管理员，清理资源
         */

        /*
        删除用户的桌牌，外键关联的会议预约待刷新表和会议室门牌待刷新表里的相关桌牌信息一并自动删除
         */
        cardMapper.deleteCardByUser(id);

        /*
        删除用户门牌设备与wifi刷新列表
         */
        doorplateMapper.deleteByUser(id);
        doorplateFlushMapper.deleteByUser(id);
        /*
        删除meeting与meetingcards
         */
        List<String> meetingIds = meetingMapper.listMeetingIdByUser(id);
        if (!CollectionUtils.isEmpty(meetingIds)) {
            meetingMapper.deleteMeetingByIds(meetingIds);
            meetingMapper.deleteMeetingCardsByMeetingIds(meetingIds);
        }
        /*
        删除会议室
         */
        conferenceRoomMapper.deleteByUser(id);
        /*
        删除用户模板
         */
        templateMapper.deleteByUser(id);
        doorplateTemplateMapper.deleteByUser(id);
        /*
        删除APP端人员及分组信息
         */
        List<String> groupIds = memberMapper.selectGroupIdsByUser(id);
        if (!CollectionUtils.isEmpty(groupIds)) {
            memberMapper.deleteGroupByIds(groupIds);
            memberMapper.deleteMemberInfoByGroupIds(groupIds);
        }
        /*
        删除APP端桌牌位置及分组信息
         */
        List<String> locationIds = locationMapper.selectLocationIdsByUser(id);
        if (!CollectionUtils.isEmpty(locationIds)) {
            locationMapper.deleteLocationByIds(locationIds);
            locationMapper.deleteLocationCardsByLocationIds(locationIds);
        }

        /*
        删除子用户及自身
         */
        List<String> childIds = authorizationMapper.selectByParentUserId(id);
        childIds.add(id);
        userMapper.deleteBatch(childIds);

        /*
        删除图片库记录数据
         */
        pictureLibraryMapper.deleteByUser(id);

        /*
         * 删除ap
         */
        List<ApBo> aps = apMapper.selectByUser(id);
        if (aps != null && aps.size() > 0) {
            List<String> apIds = new ArrayList<>(aps.size());
            for (ApBo ap : aps) {
                apIds.add(ap.getId());
            }
            if (apMapper.deleteById(apIds) > 0) {
                aps.forEach(ap -> {
                    apBroker.removeSharedReportListener(ap.getImei());
                });
            }
        }

        /*
        删除文件资源
         */
        String userPath = MessageFormat.format(uploadConfig.getTemplatePath(), id);
        boolean del = FileUtil.del(userPath);
        if (del) {
            log.info("成功释放资源：{}", userPath);
        } else {
            log.info("释放资源失败：{}", userPath);
        }
        log.info("用户：{},删除用户成功：{}", userName, JSON.toJSONString(delUser));
        return true;
    }

    public Integer edit(UserCriteria criteria) {
        UserEntity entity = UserAssembler.INSTANCE.convert2Entity(criteria);
        return userMapper.update(entity);
    }

    public PageResponseDto<UserDto> page(UserPageCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        //没有权限
        if (userIds != null && userIds.size() == 0) {
            return PageResponseDto.<UserDto>builder()
                    .total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
        }

        UserQo qo = UserQo.builder()
                .roleId(criteria.getRoleId())
                .username(criteria.getUsername())
                .userIds(userIds)
                .build();
        PageInfo<UserBo> pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> userMapper.list(qo));
        List<UserBo> bos = pageInfo.getList();
        List<UserDto> dtos = UserAssembler.INSTANCE.convert2Dtos(bos);
        return PageResponseDto.<UserDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    public Integer resetPassword(String id, String password) {
        // 密码加密
        var bcryptPasswordEncoder = new BCryptPasswordEncoder();
        String hashPass = bcryptPasswordEncoder.encode(password);
        return userMapper.updatePassword(id, hashPass);
    }

    /**
     * 用户登录
     *
     * @param bean
     * @return
     */
    public UserLoginDto login(LoginCriteria bean, HttpServletRequest request) {

        String remortIP = getRemortIP(request);
        String errorCountKey = RedisPrefix.USER_PWD_IP_ERROR_COUNT + remortIP;

        //超过3次校验验证码
        int errorCount = 0;
        Object countObj = redissionUtils.getRBucket(errorCountKey).get();
        if (countObj != null) {
            errorCount = Integer.parseInt(countObj.toString());
            if (errorCount >= 3) {
                //验证码是否正确
                if (!checkImageCode(bean.getCode(), request)) {
                    throw new BusinessException(ResultCode.USER_VERIFICATION_CODE_ERROR);
                }
            }
        }

        //判断用户名是否存在
        UserEntity user = userMapper.selectAllInfoByUserName(bean.getUserName());
        if (user == null) {
            redissionUtils.incr(errorCountKey);
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.USER_NOT_EXIST_COUNT, String.valueOf(errorCount + 1)));
        }

        String role = user.getRole();
        if ("NFC_CARD_USER".equals(role)) {
            throw new BusinessException(ResultCode.USER_NFC_ERROR);
        }

        //密码是否正确
        if (!passwordMatch(bean.getPassword(), user.getPassword())) {
            redissionUtils.incr(errorCountKey);
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.USER_PASSWORD_ERROR_COUNT, String.valueOf(errorCount + 1)));
        }

        log.info("登录入参bean：{}", bean);
        String key = RedisPrefix.REDIS_LOGIN_KEY + bean.getUserName();
        RLock lock = redissionUtils.getRLock(key);
        try {
            // 尝试加锁，最多等待0秒，上锁以后60秒自动解锁
            boolean res = lock.tryLock(0, 60, TimeUnit.SECONDS);
            if (res) {
                UserLoginDto member = loginSuccess(bean, user);
                redissionUtils.getRBucket(errorCountKey).delete();
                //Async copy common templates if not exist when login successful
                if (user.getRoleId() == 3) {
                    copyCommonTemplatesIfNotExist(user.getId());
                }
                return member;
            }
        } catch (InterruptedException e) {
            throw new BusinessException(ResultCode.USER_REMOTE_SIMULTANEOUS_LOGIN);
        } finally {
            lock.unlock();
        }

        throw new BusinessException(ResultCode.USER_LOGIN_ERROR);
    }

    /**
     * 先判断是否需要显示图片验证码，如果需要则返回验证码
     *
     * @return
     */
    public String validateCode(HttpServletRequest request) {
        String remortIP = getRemortIP(request);
        log.info("获取验证码ip:{}", remortIP);
        String errorCountKey = RedisPrefix.USER_PWD_IP_ERROR_COUNT + remortIP;

        //超过3次校验验证码
        Object countObj = redissionUtils.getRBucket(errorCountKey).get();
        if (countObj != null) {
            int errorCount = Integer.parseInt(countObj.toString());
            if (errorCount >= 3) {
                //需要生成验证码
                try {
                    return doValidateCode(remortIP);
                } catch (IOException e) {
                    log.error("生成验证码失败:{}", e);
                }
            }
        }

        return "";
    }

    /**
     * 生成图片验证码
     *
     * @throws IOException
     */
    public String doValidateCode(String remortIP) throws IOException {

        ValidateCodeCriteria vCode = new ValidateCodeCriteria(120, 40, 4, 100);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        vCode.write(baos);
        byte[] byteArray = baos.toByteArray();
        Base64Utils.encode(byteArray).trim();

        // 将图片转成二进制流传入web端
        String trim = Base64Utils.encode(byteArray).trim();
        String code = vCode.getCode();
        // 存入缓存redis
        RBucket<String> bucket = redissionUtils.getRBucket(RedisPrefix.REDIS_USER_IMAGE_CODE + remortIP);
        /**
         *图形验证码过期时间 一天24小时
         */
        bucket.set(code, RedisPrefix.IMAGE_CODE_TIME_TO_LIVE, TimeUnit.SECONDS);
        return trim;
    }

    /**
     * @param code
     * @return
     * @Description:验证图形验证码是否正确
     * @author: zhaohaixia
     * @date: 2020年12月9日 上午11:24:55
     */
    public boolean checkImageCode(String code, HttpServletRequest request) {
        log.info("====== 验证图形验证码是否正确checkImageCode start=====");

        String remortIP = getRemortIP(request);

        RBucket<String> bucket = redissionUtils.getRBucket(RedisPrefix.REDIS_USER_IMAGE_CODE + remortIP);
        String cacheCode = "";
        if (bucket.isExists()) {//判断是否存在该bucket
            cacheCode = bucket.get();
        }
        if (!StringUtils.equalsIgnoreCase(code, cacheCode)) { // 忽略验证码大小写
            log.info("验证码错误 false");
            throw new BusinessException(ResultCode.USER_VERIFICATION_CODE_ERROR);
        }

        log.info("验证码正确 true");
        return true;
    }

    private UserEntity addParameter(UserEntity userEntity) {
        // 密码加密
        String hashPass = passwordEncode(userEntity.getPassword());
        userEntity.setPassword(hashPass);

        userEntity.setId("h" + sequence.nextId());
       // userEntity.setUserId(RequestHeaderContextHolder.getUserId());
        // serEntity.setCreateBy(RequestHeaderContextHolder.getUserName());
        userEntity.setCreateTime(LocalDateTime.now());

        //计算角色
        //获取当前登录人的角色id
        //Integer roleId = RequestHeaderContextHolder.getRoleId();
        Integer roleId =null;
        if (roleId == null) {
            roleId = SysRoleEnum.NORMAL_ADMIN;
        }

        roleId += 1;
        //上一级角色建下一级角色
        userEntity.setRoleId(roleId);

        // 普通管理员，角色需要默认写上：BLE_CARD_USER
        if (roleId.equals(SysRoleEnum.NORMAL_ADMIN)) {
            userEntity.setRole("BLE_CARD_USER");
        }

        return userEntity;
    }

    /**
     * 密码加密
     *
     * @param password
     * @return
     */
    private String passwordEncode(String password) {
        var bcryptPasswordEncoder = new BCryptPasswordEncoder();
        return bcryptPasswordEncoder.encode(password);
    }

    /**
     * 密码验证
     *
     * @param password
     * @return
     */
    private boolean passwordMatch(String password, String passwordInDb) {
        var bcryptPasswordEncoder = new BCryptPasswordEncoder();
        return bcryptPasswordEncoder.matches(password, passwordInDb);
    }

    @Transactional(rollbackFor = Exception.class)
    public UserLoginDto loginSuccess(LoginCriteria bean, UserEntity user) {

        //登陆成功，保存token用户登录信息
        log.info("用户登陆成功");

        String token = UUID.randomUUID().toString();

        //存token至缓存 key为userId
//        String keyU = RedisPrefix.REDIS_USER_ID + user.getId();
//        if (redissionUtils.isExist(keyU)) {//更新token
//            redissionUtils.getRBucket(keyU).set(token, RedisPrefix.TOKEN_TIME_TO_LIVE, TimeUnit.MINUTES);
//        } else {
//            redissionUtils.setRBucket(keyU, token, RedisPrefix.TOKEN_TIME_TO_LIVE, TimeUnit.MINUTES);
//        }

        //存用户信息对象至缓存 key为token
        String keyT = RedisPrefix.REDIS_USER_TOKEN + token;
        redissionUtils.setRBucket(keyT, user, RedisPrefix.TOKEN_TIME_TO_LIVE, TimeUnit.SECONDS);

        //返回前端
        UserLoginDto dto = UserAssembler.INSTANCE.convert2UserLoginDto(user);
        dto.setToken(token);
        return dto;
    }

    @Async
    protected void copyCommonTemplatesIfNotExist(String userId) {
        if (!templateService.commonTemplatesExist(userId)) {
            try {
                templateService.copyCommonTemplates(userId);
            } catch (Exception e) {
                log.error("copyCommonTemplatesIfNotExist error", e);
            }
        }
        if (!doorplateTemplateService.commonTemplatesExist(userId)) {
            try {
                doorplateTemplateService.copyCommonTemplates(userId);
            } catch (Exception e) {
                log.error("copyDoorplateCommonTemplatesIfNotExist error", e);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void bindUser(String userId) {
        String currentUser = RequestHeaderContextHolder.getUserId();
        if (userMapper.isBinded(userId) > 0) {
            throw new BusinessException(ResultCode.USER_BINDED);
        }
        userMapper.bind(currentUser, userId);
        AuthorizationEntity entity = AuthorizationEntity.builder().parentUserId(currentUser).userId(userId).roleId(SysRoleEnum.NORMAL_ADMIN).createTime(LocalDateTime.now()).build();
        authorizationMapper.insert(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void unBindUser(String userId) {
        userMapper.unbind(userId);
        authorizationMapper.deleteByUserId(userId);
    }

    public UserBindingDto search(String username, String mac) {
        UserBindingBo bo = userMapper.search(username);
        if (bo == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        List<CardWithDualModeBO> cardList = cardMapper.listNew(CardQo.builder().mac(mac).userIds(Collections.singletonList(bo.getId())).build());
        List<DoorplateBo> doorplateList = doorplateMapper.selectList(WifiDeviceListQo.builder().mac(mac).userIds(Collections.singletonList(bo.getId())).build());
        if (cardList.size() > 0 || doorplateList.size() > 0) {
            return UserAssembler.INSTANCE.convert2BindingDto(bo);
        } else {
            return null;
        }
    }

    public boolean check(Integer id, String userId) {
        ConferenceRoomEntity entity = conferenceRoomMapper.selectById(id);
        if (entity == null) {
            return false;
        }
        return authorizationMapper.selectByParentUserId(entity.getUserId()).contains(userId) || entity.getUserId().equals(userId);
    }

    public List<UserDto> tree(String userId) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        //没有权限
        if (userIds != null && userIds.size() == 0) {
            return Collections.emptyList();
        }
        UserBo bo = userMapper.selectById(userId);
        int roleId;
        if (bo.getRoleId() == SysRoleEnum.ROOT) {
            roleId = SysRoleEnum.PLATFORM_ADMIN;
        } else if (bo.getRoleId() == SysRoleEnum.PLATFORM_ADMIN) {
            roleId = SysRoleEnum.NORMAL_ADMIN;
        } else if (bo.getRoleId() == SysRoleEnum.NORMAL_ADMIN) {
            roleId = SysRoleEnum.NORMAL_USER;
        } else {
            roleId = 0;
        }
        List<String> users = authorizationMapper.selectByParentUserIdAndRoleId(userId, roleId);
        if (CollectionUtils.isEmpty(users)) {
            return Collections.emptyList();
        }
        List<UserBo> bos = userMapper.listByIds(users);
        return UserAssembler.INSTANCE.convert2Dtos(bos);
    }
}
