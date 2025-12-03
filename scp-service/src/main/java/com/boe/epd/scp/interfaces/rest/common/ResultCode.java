package com.boe.epd.scp.interfaces.rest.common;


/**
 * @Description: 自定义返回码
 * @Version: 1.0.0
 */
public enum ResultCode implements ResultCodeInterface{

    OK(0, "success"),
    INVALID_TOKEN(2000, "invalid_token"),
    INVALID_AUTHORIZATION(2001, "权限校验失败"),

    /**************************************************************************************************
     * 业务错误码
     * 第一位 1
     * 第二位 模块 1 会议室
     *           2 会议
     *           3 蓝牙刷新
     *           4 蓝牙设备
     *           5 通用模版
     *           6 门牌
     *           7 门牌刷新
     *           8 门牌模版
     *           9 用户
     *
     * 第3,4位 业务号01开始计数
     **************************************************************************************************/
    FAIL(1000, "fail"),
    PARAMS_ERROR(1001, "无效参数"),
    ROLE_ERROR(1002, "角色错误"),
    EXCEED_LIMITS(1003, "新建数量已达上限，请删除后重试"),
    NO_RIGHTS(1004, "很遗憾，您没有预约权限"),

    /**********************************************
     *  1 会议室
     **********************************************/
    CONFERENCE_ROOM_ID_IS_NULL(1101, "会议室id不能为空"),
    CONFERENCE_ROOM_TEMPLATE_MAX_2(1102, "会议室最多只能绑定2个模板"),
    CONFERENCE_ROOM_EXIST_RUNNING_CONFERENCE(1103, "该会议室有正在进行的会议，不允许删除"),
    CONFERENCE_ROOM_NON_EXISTENT(1104, "该会议室不存在"),
    /**********************************************
     *  2 会议
     **********************************************/
    CONFERENCE_ALREADY_EXSIT(1201, "该时间段内有其他会议，请重新设置"),
    CONFERENCE_CANCEL_ERROR_ALREADY_START(1202, "已经结束的会议，不能取消"),
    CONFERENCE_CANCEL_ERROR_ALREADY_END(1203, "已经开始的会议，不能取消"),
    CONFERENCE_CANCEL_ERROR(1204, "会议取消错误"),
    CONFERENCE_NOT_EXSIT(1205, "会议不存在:"),
    CONFERENCE_DELETE_ERROR(1206, "会议删除错误"),
    CONFERENCE_PER_FLUSH_TIME_ERROR(1207, "会议提前刷新时间，超过当前时间，请重新设置"),
    CONFERENCE_UPDATE_TEMPLATE_ERROR(1208, "更新模板错误"),
    CONFERENCE_CARDS_BIND_ERROR(1209, "蓝牙桌牌绑定失败"),
    CONFERENCE_CARDS_FLUSH_TASK_ERROR(1210, "下发蓝牙刷新任务失败"),
    CONFERENCE_CARDS_FLUSH_TASK_CANCEL_ERROR(1211, "蓝牙刷新任务取消失败"),
    CONFERENCE_DOORPLATE_FLUSH_TASK_ERROR(1212, "下发门牌刷新任务失败"),
    CONFERENCE_DOORPLATE_FLUSH_BEFORE_NOW_ERROR(1213, "门牌刷新时间超过当前时间，请延后会议开始时间"),


    /**********************************************
     *  3 蓝牙刷新
     **********************************************/
    CARD_FLUSH_ID_IS_NULL(1301, "蓝牙设备刷新id不能为空"),
    /**********************************************
     *  4 蓝牙设备
     **********************************************/
    CARD_DELETE_FAIL_BOOKED(1401, "删除失败：该设备已经被预约会议，请先解绑"),
    CARD_DELETE_FAIL_FLUSH(1402, "删除失败：该设备有正在刷新的任务，请等待任务结束"),
    CARD_ADD_FAIL_DUPLICATE_MAC(1403, "此MAC地址对应的设备已被添加过，请更换MAC地址"),
    CARD_MAC_FORMAT_WRONG(1404, "蓝牙设备MAC地址输入错误，请重新输入"),
    CARD_DELETE_BANDED(1405, "已解绑该设备绑定会议室"),

    /**********************************************
     *  5 通用模版
     **********************************************/
    TEMPLATE_DELETE_FAIL(1501, "删除失败，该模板已经与预约会议绑定，请先解绑"),

    /**********************************************
     *  6 门牌
     **********************************************/
    DOORPLATE_DELETE_ERROR_ALREADY_BIND_ROOM(1601, "删除失败：该设备已经绑定了会议室，请先解绑。"),
    DOORPLATE_DELETE_ERROR_ALREADY_IN_TASK(1602, "删除失败：该设备有正在刷新的任务，请等待任务结束。"),
    DOORPLATE_ADD_ERROR_ID_ALREADY_EXIST(1603, "添加WiFi设备失败: 设备Id不能重复"),
    DOORPLATE_TASK_NOT_EXIST(1604, "刷新任务不存在id:"),
    DOORPLATE_MAC_ILLEGAL(1605, "门牌设备id格式错误"),


    /**********************************************
     *  7 门牌刷新
     **********************************************/

    /**********************************************
     *  8 门牌模版
     **********************************************/
    DOORPLATE_TEMPLATE_DELETE_FAIL(1801, "删除失败：该模板已经与会议室绑定，请先解绑"),

    /**********************************************
     *  9 用户
     **********************************************/
    USER_ALREADY_EXIST(1901, "该用户名已存在"),
    USER_NOT_EXIST(1902, "用户不存在"),
    USER_FILE_FORMAT_ERROR(1903, "文件格式不正确"),
    USER_VERIFICATION_CODE_ERROR(1904, "验证码错误"),
    USER_NOT_EXIST_COUNT(1905, "用户不存在。错误次数:"),
    USER_PASSWORD_ERROR_COUNT(1906, "密码错误。错误次数:"),
    USER_REMOTE_SIMULTANEOUS_LOGIN(1907, "存在异地同时登录，请重新登录"),
    USER_LOGIN_ERROR(1908, "登录失败，请重新尝试"),
    USER_FORMER_PASSWORD_TYPED_WRONG(1909, "用户原密码输入错误"),
    USER_DATA_ERROR(1910, "用户数据格式错误"),
    USER_NFC_ERROR(1910, "不支持nfc用户"),
    USER_BINDED(1911, "用户已绑定平台管理员"),
    USER_CANNOT_REMOVE(1912, "用户无法删除"),

    /**********************************************
     *  31xx 图片库
     **********************************************/
    PICTURE_LIBRARY_MAX_50(3101, "已超最大可建图片数量"),
    PICTURE_LIBRARY_ALREADY_EXISTS(3102, "已存在同名图片"),
    PICTURE_LIBRARY_UPLOAD_FAILED(3103, "上传图片失败"),

    /**********************************************
     *  32xx AP设备
     **********************************************/
    AP_MAC_FORMAT_WRONG(3201, "ap设备MAC地址输入错误，请重新输入"),
    AP_MAC_ALREADY_EXISTS(3202, "已存在相同mac的ap设备"),

    UPLOAD_FILE_TYPE_ERROR(3104,"上传文件格式不符"),
    UPLOAD_FILE_ERROR(3105,"上传文件错误"),
    VERSION_EXISTS(3106,"版本号已存在"),
    DEVICE_NULL(3107,"请选择要升级的设备"),


    TASK_DEVICE_CONTAIN_NULL(2115,"设备mac是空的"),

    DEVICE_NOT_ONLINE(1405, "双模设备wifi未连接，网页升级需要wifi连接"),
    OTA_IS_MATCH_DEVICE(1407, "OTA文件与设备类型不符"),
    OTA_FILE_NOT_EXISTS(1406, "OTA文件不存在"),

    DEVICE_IS_WORKING(14099, "任务未下发，设备正在工作中，请30s后在重试"),
    ;

    private int code;
    private String message;

    ResultCode() {
    }

    private ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ResultCode getResultEnum(int code) {
        for (ResultCode type : ResultCode.values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return FAIL;
    }

    public static ResultCode getResultEnum(String message) {
        for (ResultCode type : ResultCode.values()) {
            if (type.getMessage().equals(message)) {
                return type;
            }
        }
        return FAIL;
    }


    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
