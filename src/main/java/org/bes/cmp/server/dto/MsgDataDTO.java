package org.bes.cmp.server.dto;

import io.netty.channel.ChannelHandlerContext;
import lombok.Data;

@Data
public class MsgDataDTO {

    // 开始标志
    private Integer startSign;
    // 消息类型
    private Integer msgType;
    // 消息产生时间
    private Long timeStamp;
    // 消息体字节长度
    private Integer lenOfBody;
    // 具体消息内容
    private String msgBody;
    // 具体标识那个通道
    private String clientId;

    private ChannelHandlerContext ctx;
}
