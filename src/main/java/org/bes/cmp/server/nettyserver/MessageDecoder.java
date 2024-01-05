package org.bes.cmp.server.nettyserver;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.utils.MsgHandleUtil;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class MessageDecoder extends ByteToMessageDecoder {


    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        if (in.readableBytes() <= 0) {
            return;
        }
        byte[] data = new byte[in.readableBytes()];
        in.readBytes(data);
        log.info("#####服务器端收到的原始报文数据为：" + Arrays.toString(data));
        List<MsgDataDTO> result = MsgHandleUtil.parseMessage(data);
        out.addAll(result);
    }
}
