package org.bes.cmp.server.nettyserver;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.bes.cmp.server.apis.AlarmApiAdaptor;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;

@Component
@ChannelHandler.Sharable
public class MessageHandler extends SimpleChannelInboundHandler<MsgDataDTO> {

    @Autowired
    private AlarmApiAdaptor alarmApiAdaptor;

    //GlobalEventExecutor.INSTANCE 是全局的事件执行器，是一个单例

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    //表示 channel 处于就绪状态, 提示上线
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
    }

    //表示 channel 处于不活动状态
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
    }

    //读取数据
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MsgDataDTO msg) throws Exception {
        //获取到当前 channel
        Channel channel = ctx.channel();
        msg.setClientId(channel.remoteAddress().toString());
        msg.setCtx(ctx);
        alarmApiAdaptor.parseMsgAndInvokeApi(msg);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        //关闭通道
        ctx.close();
    }
}