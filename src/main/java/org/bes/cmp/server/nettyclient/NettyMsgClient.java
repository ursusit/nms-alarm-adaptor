package org.bes.cmp.server.nettyclient;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.bes.cmp.server.enums.RequestTypeEnum;
import org.bes.cmp.server.utils.MsgHandleUtil;

public class NettyMsgClient {

    private boolean running = false; //连接状态

    public static void main(String[] args) {
        NettyMsgClient client = new NettyMsgClient();
        client.start();
    }

    public void start() {
        try {
            Channel channel = getchannel();
            System.out.println("本地端口：" + channel.localAddress());
            running = true;
            reqLoginAlarm(channel);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private Channel getchannel() {
        EventLoopGroup group = new NioEventLoopGroup();
        Channel channel = null;
        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new ClientDecoder());
                            pipeline.addLast(new ClientHandler());
                        }
                    })
                    .option(ChannelOption.TCP_NODELAY, true);
            channel = bootstrap.connect("0.0.0.0", 8081).sync().channel();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
//            group.shutdownGracefully();
        }
        return channel;
    }

    public void reqLoginAlarm(Channel channel) {
        String body = "reqLoginAlarm;user=one;key=qw#$@;type=msg";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_LOGIN_ALARM.getCode(), body);
        writeAndFlush(channel, bytes);
    }

    public void writeAndFlush(Channel channel, byte[] bytes) {
        ByteBuf buf = Unpooled.copiedBuffer(bytes);
        channel.writeAndFlush(buf);

    }

    public void shutDown(Channel channel) {
        if (channel.isOpen()) {
            channel.close();
        }
    }

}