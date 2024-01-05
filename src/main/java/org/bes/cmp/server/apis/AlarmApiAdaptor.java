package org.bes.cmp.server.apis;

import com.alibaba.fastjson.JSON;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.bes.cmp.server.conf.AlarmConfig;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.enums.RequestTypeEnum;
import org.bes.cmp.server.exception.api.ApiException;
import org.bes.cmp.server.exception.protocol.ProtocolException;
import org.bes.cmp.server.utils.SendMessageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static org.bes.cmp.server.enums.ApiErrorEnum.NOT_FOUND_METHOD;
import static org.bes.cmp.server.enums.ProtocolErrorEnum.MESSAGE_MISSING_MSG_TYPE;

@Slf4j
@Component
public class AlarmApiAdaptor {
    @Autowired
    private AlarmApi alarmApi;
    @Autowired
    private AlarmConfig alarmConfig;

    public Object parseMsgAndInvokeApi(MsgDataDTO msgDataDTO) throws NoSuchMethodException {
        log.info("#####收到客户端请求的信息为：" + JSON.toJSONString(msgDataDTO));
        checkAndUpdateBeatTime(msgDataDTO);
        if (Objects.isNull(msgDataDTO) || Objects.isNull(msgDataDTO.getMsgType())) {
            throw new ProtocolException(MESSAGE_MISSING_MSG_TYPE);
        }
        RequestTypeEnum requestTypeEnum = RequestTypeEnum.getRequestTypeByCode(msgDataDTO.getMsgType());
        Method declaredMethod = AlarmApi.class.getDeclaredMethod(requestTypeEnum.getReqMethod(), MsgDataDTO.class);
        if (Objects.isNull(declaredMethod)) {
            throw new ApiException(NOT_FOUND_METHOD, requestTypeEnum.getReqMethod());
        }
        Object invoke = null;
        try {
            invoke = declaredMethod.invoke(alarmApi, msgDataDTO);
        } catch (Exception e) {
            log.error("#####服务器发生异常，异常信息为：{}", e.getMessage(), e);
        }
        return invoke;
    }

    private void checkAndUpdateBeatTime(MsgDataDTO msgDataDTO) {
        if (Objects.isNull(msgDataDTO) || !StringUtils.hasLength(msgDataDTO.getClientId())) {
            return;
        }
        if (RequestTypeEnum.REQ_HEART_BEAT.getCode() == msgDataDTO.getMsgType()) {
            ChannelHandlerContext channelHandlerContext = SendMessageUtil.get(msgDataDTO.getClientId());
            if (Objects.isNull(channelHandlerContext)) {
                return;
            }
            SendMessageUtil.put(msgDataDTO.getClientId(), channelHandlerContext, TimeUnit.SECONDS, alarmConfig.getBeatTimeout());
        }
    }
}
