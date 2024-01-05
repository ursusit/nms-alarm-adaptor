package org.bes.cmp.server.nettyclient;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.enums.RequestTypeEnum;
import org.bes.cmp.server.utils.MsgHandleUtil;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

class ClientHandler extends SimpleChannelInboundHandler<MsgDataDTO> {

    private long lastSendTime; //最后一次发送数据的时间

    @Override
    public void channelActive(ChannelHandlerContext ctx) {

    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, MsgDataDTO msgDataDTO) throws Exception {

        Channel channel = channelHandlerContext.channel();
        handleMsg(channel, msgDataDTO);
    }


    public void handleMsg(Channel channel, MsgDataDTO msgDataDTO) throws IOException, InterruptedException {
        lastSendTime = System.currentTimeMillis();
        RequestTypeEnum requestTypeByCode = RequestTypeEnum.getRequestTypeByCode(msgDataDTO.getMsgType());
        if (Objects.isNull(requestTypeByCode)) {
            return;
        }
        switch (requestTypeByCode) {
            case ACK_LOGIN_ALARM:// 登录的回复
                // 如果登录失败就退出线程了
                if (msgDataDTO.getMsgBody().contains("fail")) {
                    // 登录失败再次尝试登录
                    reqLoginAlarm(channel);
                    return;
                }
                System.out.println("登录成功！");
                // 登录成功开始检测有没有实时数据，没有则发送心跳
                checkAndSendBeat(channel);
                break;
            case REAL_TIME_ALARM: // 实时告警
                System.out.println("实时告警消息为：" + msgDataDTO.getMsgBody());
                lastSendTime = System.currentTimeMillis();
                // 发现告警序号不连续，发送消息同步请求
                //reqSyncAlarmMsg();
                break;
            case ACK_SYNC_ALARM_MSG:
                System.out.println("消息同步响应：" + msgDataDTO.getMsgBody());
                break;
            case ACK_HEART_BEAT:
                lastSendTime = System.currentTimeMillis();
                System.out.println("心跳响应：" + msgDataDTO.getMsgBody());
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + requestTypeByCode);
        }
    }

    // NMS发给OMC的登录请求消息（下行）
    public void reqLoginAlarm(Channel channel) {
        String body = "reqLoginAlarm;user=one;key=qw#$@;type=msg";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_LOGIN_ALARM.getCode(), body);
        writeAndFlush(channel, bytes);
    }

    public void writeAndFlush(Channel channel, byte[] bytes) {
        ByteBuf buf = Unpooled.copiedBuffer(bytes);
        channel.writeAndFlush(buf);
    }

    private void reqHeartBeat(Channel channel) {
        String body = "reqHeartBeat;reqId=33";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_HEART_BEAT.getCode(), body);
        writeAndFlush(channel, bytes);
        channel.flush();
    }

    private void reqSyncAlarmMsg(Channel channel) {
        String body = "reqSyncAlarmMsg;reqId=33;alarmSeq=3";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_SYNC_ALARM_MSG.getCode(), body);
        writeAndFlush(channel, bytes);
    }

    private void closeConnAlarm(Channel channel) {
        String body = "closeConnAlarm";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.CLOSE_CONN_ALARM.getCode(), body);
        writeAndFlush(channel, bytes);
    }


    private void checkAndSendBeat(Channel channel) {
        CompletableFuture.supplyAsync(() -> {
            int count = 0;
            while (true) {
                if (System.currentTimeMillis() - lastSendTime > 5000) {
                    try {
                        reqHeartBeat(channel);
                        Thread.sleep(5100);
                        System.out.println("发送心跳" + count++);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });

    }


}
