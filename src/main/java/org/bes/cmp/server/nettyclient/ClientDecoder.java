package org.bes.cmp.server.nettyclient;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.utils.MsgHandleUtil;

import java.util.List;

public class ClientDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        if (in.readableBytes() <= 0) {
            return;
        }
        byte[] data = new byte[in.readableBytes()];
        in.readBytes(data);
        List<MsgDataDTO> msgDataDTO = MsgHandleUtil.parseMessage(data);
        out.addAll(msgDataDTO);
        ctx.flush();
    }
}
