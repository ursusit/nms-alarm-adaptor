package org.bes.cmp.server.utils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import org.bes.cmp.server.apis.AlarmApi;
import org.bes.cmp.server.cache.ExpireCacheMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class SendMessageUtil {

    private static final Logger logger = LoggerFactory.getLogger(AlarmApi.class);

    private static ExpireCacheMap<String> channelMap = ExpireCacheMap.getInstance();

    public static void put(String key, ChannelHandlerContext ctx, TimeUnit timeUnit, Long expireTime) {
        channelMap.put(key, ctx, timeUnit, expireTime);
    }

    public static void put(String key, ChannelHandlerContext ctx) {
        channelMap.put(key, ctx);
    }

    public static ChannelHandlerContext get(String key) {
        return channelMap.get(key);
    }

    public static void sendMsgToAll(byte[] bytes) {
        if (channelMap.size() <= 0) {
            return;
        }
        for (String key : channelMap.keys()) {
            sendMsgToOne(key, bytes);

        }
    }

    public static void sendMsgToOne(String key, byte[] data) {
        if (!channelMap.containsKey(key)) {
            return;
        }
        if (Objects.isNull(channelMap.get(key))) {
            channelMap.removeKey(key);
        }
        ChannelHandlerContext ctx = channelMap.get(key);
        if (Objects.nonNull(ctx.channel()) && ctx.channel().isActive()) {
            ByteBuf buf = Unpooled.copiedBuffer(data);
            ChannelFuture channelFuture = ctx.channel().writeAndFlush(buf);
            boolean success = channelFuture.isSuccess();
            logger.info("发送消息sendMsgToOne {} {}", key, success);
            try {
                TimeUnit.MILLISECONDS.sleep(100L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static void remove(String key) {
        if (!channelMap.containsKey(key)) {
            return;
        }
        if (Objects.isNull(channelMap.get(key))) {
            channelMap.removeKey(key);
        }
        ChannelHandlerContext ctx = channelMap.get(key);
        ctx.close();
        channelMap.removeKey(key);
    }


}
