package com.boe.epd.scp.device.broker.tcp.handler;

import com.alibaba.fastjson.JSON;


import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;

import com.boe.epd.scp.device.broker.tcp.NettySendCallback;

import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;
import com.boe.epd.scp.device.broker.tcp.message.down.ImageDistributionMessage;
import com.boe.epd.scp.device.broker.tcp.message.up.reply.ImageUpdateReply;
//import com.boe.signage.repository.entity.DeviceEntity;
//import com.boe.signage.repository.entity.TaskEntity;
//import com.boe.signage.repository.entity.TaskMergeDeviceEntity;
//import com.boe.signage.repository.mapper.DeviceMapper;
//import com.boe.signage.repository.mapper.TaskMapper;
//import com.boe.signage.repository.mapper.TaskMergeDeviceMapper;
//import com.boe.signage.repository.mapper.TaskMergeTemplateMapper;


import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;
import com.boe.epd.scp.device.broker.tcp.redis.RedissonUtil;


import com.boe.epd.scp.device.broker.tcp.task.TaskSchedulerData;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


/**
 * @author 10064858
 * @date 2024/11/11 15:43
 */
@Slf4j
public class ImageUpdateReplyHandler extends SignageNettyHandler {
    static final String PICTURE_PATH = "/file/outBin/";
    private static final String MAC_PATTERN = "^(([0-9a-fA-F]{2} ){5})([0-9a-fA-F]{2})$";
    private final NettyAppHandler nettyAppHandler;
//    private final DeviceMapper deviceMapper;
//    private final TaskMapper taskMapper;
//    private final TaskMergeDeviceMapper taskMergeDeviceMapper;
//    private final TaskMergeTemplateMapper taskMergeTemplateMapper;
    private final RedissonUtil redissonUtil;




    private final TaskSchedulerData taskSchedulerData;

    private final String host;

    private final String port;

    private final String sslm;
    private  final  String cron;

    private final NettySendCallback nettySendCallback;




    public ImageUpdateReplyHandler(NettyAppHandler nettyAppHandler, RedissonUtil redissonUtil,
                                    TaskSchedulerData taskSchedulerData, String host, String port, String sslm,
                                   String cron, NettySendCallback nettySendCallback
    ) {
        this.nettyAppHandler = nettyAppHandler;

        this.redissonUtil = redissonUtil;

//        this.outBinPath = outBinPath;

        this.taskSchedulerData=taskSchedulerData;
        this.host=host;
        this.port=port;
        this.sslm=sslm;
        this.cron=cron;
        this.nettySendCallback=nettySendCallback;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(ChannelHandlerContext ctx, Object msg) {
        ImageUpdateReply imageUpdateReply = JSON.parseObject(msg.toString(), ImageUpdateReply.class);
        LocalDateTime now = LocalDateTime.now();
        String mac = imageUpdateReply.getMac();

        log.info("进入");
        if (!StringUtils.hasText(mac) || !mac.matches(MAC_PATTERN)) {
            log.warn("设备mac不合法：{}", mac);
        }

//
//        Boolean state = deviceMapper.exists(imageUpdateReply.getMac());
//        if (!state) {
//            return;
//        }
//
//        if(imageUpdateReply.getCmdReceiveOK()!=null&&imageUpdateReply.getCmdReceiveOK().equals(1)){
//            taskMergeDeviceMapper.updateOKCmdReceiveState(mac, imageUpdateReply.getCmd_id());
//            taskSchedulerData.cancelTask(imageUpdateReply.getMac()+"-"+imageUpdateReply.getCmd_id());
//            return;
//        }
//
//        if(receive_BUSY(imageUpdateReply)){
//            return;
//        }
//
//
//        Integer taskId = taskMapper.existsByCmdId(imageUpdateReply.getCmd_id());
//        String keyT = RedisKey.IMAGE_DISTRIBUTION + imageUpdateReply.getCmd() + "_" + imageUpdateReply.getCmd_id();
//        RLock lock = redissonUtil.getRLock(imageUpdateReply.getCmd_id());
//        TaskMergeDeviceEntity taskMergeDeviceEntity = taskMergeDeviceMapper.selectByCMDId(imageUpdateReply.getCmd_id(), imageUpdateReply.getMac(), taskId);
//        Integer count;
//        try {
//            lock.lock();
//            redissonUtil.setRBucket(imageUpdateReply.getCmd_id()+"######"+"TASK_TIME_OUT", 1, 240, TimeUnit.SECONDS);
//            if (redissonUtil.getRBucket(keyT).get() != null) {
//                count = (Integer) redissonUtil.getRBucket(keyT).get();
//                if (count > 0) {
//                    if(Objects.equals(String.valueOf(imageUpdateReply.getResult()), DeviceReplyMessageResultEnum.PICTURE_UPDATE_OK.getCodeName())){
//                        count--;
//                        //多任务cout计数
//                        redissonUtil.setRBucket(keyT, count, 1, TimeUnit.DAYS);
//                        taskMergeDeviceEntity.setFinishState(1);
//                        taskMergeDeviceMapper.updateByDeviceReply(taskMergeDeviceEntity);
//                        TaskEntity taskEntity = taskMapper.selectByCmdId(imageUpdateReply.getCmd_id());
//                        if (taskEntity.getState().equals(String.valueOf(TaskResultEnum.TASK_IS_NOT_FINISH.getCode())) || taskEntity.getState().equals(String.valueOf(TaskResultEnum.DEVICE_DOWNLOADING.getCode())) || taskEntity.getState().equals(String.valueOf(TaskResultEnum.TASK_IS_AUDIT.getCode()))){
//                            taskMapper.updateTaskByRDeviceReply(imageUpdateReply.getCmd_id(), String.valueOf(TaskResultEnum.DEVICE_DOWNLOADING.getCode()));
//                        }
//                    }else {
//                        //todo 新增回复
//                        List<String> binPath=taskMergeTemplateMapper.getFileBinPath(taskId);
//                        if(binPath.size()==1&&
//                                (
//                                        Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.DEVICE_OUTLINE.getCodeName())
//                                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.PICTURE_BIN_ERROR.getCodeName()))
//                                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.HTTP_DOWNLOAD_SIZE_ERROR.getCodeName())
//                                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.PICTURE_HTTP_TIME_OUT.getCodeName())
//                        ){
//
//                            ImageDistributionMessage imageDistributionMessage = ImageDistributionMessage.builder()
//                                    .mac(mac)
//                                    .cmd(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getCMD())
//                                    .direction(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getDirection())
//                                    .version("1.0")
//                                    .cmd_id(imageUpdateReply.getCmd_id())
//                                    .host(host)
//                                    .port(port)
//                                    .side(1)
//                                    .ssl(sslm)
//                                    //这里是测试图片
//                                    .path(PICTURE_PATH + binPath.get(0))
//                                    .build();
//                            String jsonStr = JSON.toJSONString(imageDistributionMessage);
//                            //String key = mac + "-" + imageUpdateReply.getCmd_id();
//                            log.info("设备{}回复:  {}",mac,jsonStr);
//                            //ctx.writeAndFlush(jsonStr+"#");
//                            nettyAppHandler.sendMsg(mac, jsonStr, nettySendCallback);
//                            //nettyAppHandler.sendMsg(mac, jsonStr);
//
//                           // nettyAppHandler.createDynamicTask(key, cron, jsonStr, mac,imageUpdateReply.getCmd_id());
//                        }
//                        taskMapper.updateByImageCarouseReply(String.valueOf(TaskResultEnum.TASK_IS_ERROR.getCode()), taskId);
//                        taskMergeDeviceEntity.setFinishState(Integer.valueOf(imageUpdateReply.getResult()));
//                        taskMergeDeviceMapper.updateByDeviceReply(taskMergeDeviceEntity);
//                    }
//                }
//                if (count == 0) {
//                    //任务已完成
//                    taskMergeDeviceEntity.setFinishState(Integer.valueOf(imageUpdateReply.getResult()));
//                    if(imageUpdateReply.getResult().equals(DeviceReplyMessageResultEnum.PICTURE_UPDATE_OK.getCodeName()))
//                        taskMapper.updateByImageCarouseReply(String.valueOf(TaskResultEnum.TASK_IS_OVER.getCode()), taskId);
//                    else
//                        taskMapper.updateByImageCarouseReply(String.valueOf(TaskResultEnum.TASK_IS_ERROR.getCode()), taskId);
//                    //删除bin文件
//                   // taskMergeDeviceEntity.setFinishState(DeviceReplyMessageResultEnum.PICTURE_UPDATE_OK.getCodeFromCodes(imageUpdateReply.getResult()));
//                    LocalDateTime now1 = LocalDateTime.now();
//                    taskMergeDeviceEntity.setFinishTime(now1);
//                    taskMergeDeviceMapper.updateByDeviceReply(taskMergeDeviceEntity);
//                }
//
//            }
//        }catch (Exception e){
//            //log.error(ResultCode.MINIO_DELETE_ERROR.getMessage() + e);
//        }finally {
//            lock.unlock();
//        }
//        DeviceEntity deviceEntity = DeviceEntity.builder()
//                .mac(imageUpdateReply.getMac())
//                .reportTime(now)
//                .build();
//        deviceMapper.updateByMac(deviceEntity);

    }

    private boolean receive_BUSY(ImageUpdateReply reply){
        String cmdKeyT = RedisKey.IMAGE_DEVICE_COUNT + "_" + reply.getMac() + "_" + reply.getCmd_id() + "#######";
//        redissonUtil.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);
        RBucket<Integer> bucket = redissonUtil.getRBucket(cmdKeyT);
        Integer count = bucket.get();

        if(count>=3){
            return true;
        }else {
            count++;
        }
        redissonUtil.setRBucket(cmdKeyT, count, 120, TimeUnit.SECONDS);
        return false;
    }


}
