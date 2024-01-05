package org.bes.cmp.server.cache;


import io.netty.channel.ChannelHandlerContext;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import java.util.Objects;
import java.util.concurrent.*;

public class ExpireCacheMap<K> {
    private static final Integer EXECUTE_CLEAR_DATA_INTERVAL = 30;
    private volatile static ExpireCacheMap instance;

    private ConcurrentHashMap<K, ExpireCacheWrap> concurrentHashMap;
    private ScheduledExecutorService scheduledPool;


    private ExpireCacheMap() {
        this.concurrentHashMap = new ConcurrentHashMap<>();
        ThreadFactory threadFactory = new CustomizableThreadFactory("expire-cache-map-pool");
        this.scheduledPool = Executors.newScheduledThreadPool(1, threadFactory);
        checkAndClearData();
    }

    public static ExpireCacheMap getInstance() {
        if (instance == null) {
            synchronized (ExpireCacheMap.class) {
                if (instance == null) {
                    instance = new ExpireCacheMap();
                }
            }
        }
        return instance;
    }

    private void checkAndClearData() {
        this.scheduledPool.scheduleWithFixedDelay(() -> {
            for (K key : this.concurrentHashMap.keySet()) {
                ExpireCacheWrap expireCacheWrap = this.concurrentHashMap.get(key);
                if (Objects.isNull(expireCacheWrap)) {
                    this.concurrentHashMap.remove(key);
                    continue;
                }
                if (isExpired(expireCacheWrap)) {
                    expireCacheWrap.getValue().close();
                    this.concurrentHashMap.remove(key);
                }
            }
        }, EXECUTE_CLEAR_DATA_INTERVAL, EXECUTE_CLEAR_DATA_INTERVAL, TimeUnit.SECONDS);
    }

    public Integer size() {
        return this.concurrentHashMap.size();
    }

    public ConcurrentHashMap.KeySetView<K, ExpireCacheWrap> keys() {
        ConcurrentHashMap.KeySetView<K, ExpireCacheWrap> ks = concurrentHashMap.keySet();
        return ks;
    }

    public Boolean containsKey(K key) {
        return concurrentHashMap.containsKey(key);
    }

    public ExpireCacheWrap removeKey(K key) {
        ExpireCacheWrap remove = concurrentHashMap.remove(key);
        return remove;
    }

    public ChannelHandlerContext get(Object key) {
        ExpireCacheWrap expireCacheWrap = this.concurrentHashMap.get(key);
        if (Objects.isNull(expireCacheWrap)) {
            return null;
        }
        boolean expired = isExpired(expireCacheWrap);
        if (expired) {
            expireCacheWrap.getValue().close();
            this.concurrentHashMap.remove(key);
            return null;
        }
        return expireCacheWrap.getValue();
    }

    private boolean isExpired(ExpireCacheWrap expireCacheWrap) {
        if (Objects.isNull(expireCacheWrap.getExpireTime()) || Objects.isNull(expireCacheWrap.getTimeUnit())) {
            return false;
        }
        long l1 = expireCacheWrap.getTimeUnit().toMillis(expireCacheWrap.getExpireTime());
        if ((expireCacheWrap.getInsertTime() + l1) <= System.currentTimeMillis()) {
            return true;
        }
        return false;
    }


    public Object put(K key, io.netty.channel.ChannelHandlerContext value, TimeUnit timeUnit, Long expireTime) {
        ExpireCacheWrap expireCacheWrap = new ExpireCacheWrap(value, System.currentTimeMillis(), timeUnit, expireTime);
        return this.concurrentHashMap.put(key, expireCacheWrap);
    }

    public Object put(K key, io.netty.channel.ChannelHandlerContext value) {
        ExpireCacheWrap expireCacheWrap = new ExpireCacheWrap(value, System.currentTimeMillis(), null, null);
        return this.concurrentHashMap.put(key, expireCacheWrap);
    }

    private class ExpireCacheWrap {
        /**
         * 缓存数据
         */
        private ChannelHandlerContext value;
        /**
         * 插入时间
         */
        private final Long insertTime;
        /**
         * 过期时间单位
         */
        private TimeUnit timeUnit;
        /**
         * 过期时长
         */
        private Long expireTime;


        public ExpireCacheWrap(ChannelHandlerContext value, Long insertTime, TimeUnit timeUnit, Long expireTime) {
            this.value = value;
            this.insertTime = insertTime;
            this.timeUnit = timeUnit;
            this.expireTime = expireTime;
        }

        public ChannelHandlerContext getValue() {
            return value;
        }

        public Long getInsertTime() {
            return this.insertTime;
        }

        public TimeUnit getTimeUnit() {
            return timeUnit;
        }

        public Long getExpireTime() {
            return expireTime;
        }
    }

}
