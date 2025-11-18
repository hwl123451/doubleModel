package com.boe.epd.scp.device.broker.tcp.redis;

import org.redisson.api.*;
import org.redisson.client.codec.StringCodec;
import org.redisson.codec.JsonJacksonCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * @author 10064858
 * @date 2024/11/22 16:53
 */

public class RedissonUtil {

    private final RedissonClient redissonClient;



    public RedissonUtil(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }



    public RedissonClient getRedissonClient(){
        return redissonClient;
    }


    /**
     *  判断 key 是否存在
     * @param objectName
     * @return
     */
    public  Boolean isExist(String objectName) {
        if (getRBucket(objectName).isExists() && null !=getRBucket(objectName) ) {
            return true;
        }
        return false;

    }


    /**
     * 获取字符串对象
     *
     * @param objectName
     * @return
     */
    public <V> RBucket<V> getRBucket(String objectName) {
        RBucket<V> bucket = redissonClient.getBucket(objectName, JsonJacksonCodec.INSTANCE);
        return bucket;
    }


    /**
     * 获取字符串对象
     *
     * @param objectName
     * @return
     */
    public <V> RBucket<V> getRBucketByString(String objectName) {
        RBucket<V> bucket = redissonClient.getBucket(objectName, StringCodec.INSTANCE);
        return bucket;
    }

//    /**
//     * 获取key的值
//     * @param key
//     * @return
//     */
//    public <V> V getRBucketValue(String key, Class<V> clz) {
//        RBucket<String> bucket = getRBucket(key);
//        String val = bucket.get();
//        if(StringUtils.isEmpty(val))
//            return null;
//
//        return JSON.parseObject(val, clz);
//    }

    /**
     * 赋值
     * @param key
     * @param value
     * @param <V>
     */
    public <V> void setValue(String key, V value) {
//        String val = JSON.toJSONString(value);
        getRBucket(key).set(value);
    }

    /**
     * 赋值
     * @param key
     * @param value
     * @param <V>
     */
    public <V> void setValueAsync(String key, V value, long redisExpiredTime, TimeUnit timeUnit) {
//        String val = JSON.toJSONString(value);
        getRBucket(key).setAsync(value, redisExpiredTime, timeUnit);
    }

    /**
     * 删除
     * @param key
     */
    public boolean deleteRBucket(String key) {
        return getRBucket(key).delete();
    }

    public void deleteKeysByPattern(String pattern) {
        RKeys keys = redissonClient.getKeys();
        Set<String> keysSet = (Set<String>) keys.getKeysByPattern(pattern);
        for (String key : keysSet) {
            deleteRBucket(key);
        }
    }

    /**
     * 获取Map对象
     *
     * @param objectName
     * @return
     */
    public <K, V> RMap<K, V> getRMap(String objectName) {
        RMap<K, V> map = redissonClient.getMap(objectName,JsonJacksonCodec.INSTANCE);
        return map;
    }

    /**
     * 获取Map对象
     *
     * @param objectName
     * @return
     */
    public <K, V> RMap<K, V> getRMapByString(String objectName) {
        RMap<K, V> map = redissonClient.getMap(objectName,StringCodec.INSTANCE);
        return map;
    }

//    /**
//     * 获取Map对象(带本地缓存的map对象，具体使用方法在学习中)
//     *
//     * @param objectName
//     * @return
//     */
//    public <K, V> RLocalCachedMap<K, V> getRLocalCachedMap(String objectName) {
//    	RLocalCachedMap<K, V> map = redissonClient.getLocalCachedMap(objectName, LocalCachedMapOptions.defaults().cacheSize(1).syncStrategy(SyncStrategy.INVALIDATE));
//    	return map;
//    }

    /**
     * 获取有序集合
     *
     * @param objectName
     * @return
     */
    public <V> RSortedSet<V> getRSortedSet(String objectName) {
        RSortedSet<V> sortedSet = redissonClient.getSortedSet(objectName,JsonJacksonCodec.INSTANCE);
        return sortedSet;
    }

    /**
     * 获取集合
     *
     * @param objectName
     * @return
     */
    public <V> RSet<V> getRSet(String objectName) {
        RSet<V> rSet = redissonClient.getSet(objectName,JsonJacksonCodec.INSTANCE);
        return rSet;
    }

    /**
     * 获取列表
     *
     * @param objectName
     * @return
     */
    public <V> RList<V> getRList(String objectName) {
        RList<V> rList = redissonClient.getList(objectName,JsonJacksonCodec.INSTANCE);
        return rList;
    }

    /**
     * 获取锁
     *
     * @param objectName
     * @return
     */
    public RLock getRLock(String objectName) {
        RLock rLock = redissonClient.getLock(objectName);
        return rLock;
    }

    /**
     * 获取原子数
     * @param objectName
     * @return
     */
    public RAtomicLong getRAtomicLong(String objectName) {
        RAtomicLong rAtomicLong = redissonClient.getAtomicLong(objectName);
        return rAtomicLong;
    }

    /**
     * 自增
     * @param key       redis key
     * @return
     */
    public long incr(String key){
        return redissonClient.getAtomicLong(key).getAndIncrement();
    }

    /**
     * 自增
     * @param key       redis key
     * @param l         自增数量
     * @return
     */
    public long incr(String key, long l){
        return redissonClient.getAtomicLong(key).getAndAdd(l);
    }

    /**
     * 赋值 有效期
     * @param key
     * @param value
     * @param timeToLive
     * @param timeUnit
     * @param <V>
     */
    public <V> void setRBucket(String key, V value, long timeToLive, TimeUnit timeUnit) {
        getRBucket(key).set(value, timeToLive, timeUnit);
    }


    /**
     * 获取key
     *
     * @return
     */
    public Stream<String> getKeysStream() {
        return redissonClient.getKeys().getKeysStream();
    }

    /**
     * 赋值
     * @param key
     * @param value
     * @param <V>
     */
    public <V> void setRBucket(String key, V value) {
        getRBucket(key).set(value);
    }


    /**
     * 根据模式删除匹配的多个key（支持通配符*、?）
     * @param pattern 模式字符串，如 "TASK_SEND_MESSAGE_mac_*"
     * @return 删除的key数量
     */

}
