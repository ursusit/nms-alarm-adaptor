package org.bes.cmp.server.utils;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.bes.cmp.server.dto.MsgBodyDTO;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.exception.protocol.ProtocolException;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static org.bes.cmp.server.enums.ProtocolErrorEnum.*;

@Slf4j
public class MsgHandleUtil {

    private static final int MSG_HEADER_LEN = 9;
    private static final int MSG_TIMESTAMP_START_LOCATION = 3;
    private static final int MSG_LEN_OF_BODY_START_LOCATION = 7;
    private static final int MSG_TYPE_OF_BODY_START_LOCATION = 2;
    private static final int MSG_START_SIGN = 0xFFFF;
    private static final int MSG_BODY_START_LOCATION = 9;
    private static final String MSG_BODY_SEPARATOR = ";";

    public static List<MsgDataDTO> parseMessage(byte[] messageData) {
        List<MsgDataDTO> result = new ArrayList<>();
        try {
            if (Objects.isNull(messageData) || messageData.length <= MSG_HEADER_LEN) {
                throw new ProtocolException(PROTOCOL_MESSAGE_MISSING);
            }
            // 创建 ByteArrayInputStream 来读取字节数组
            ByteArrayInputStream inputStream = new ByteArrayInputStream(messageData);
            // 创建 DataInputStream 来读取字节流数据
            DataInputStream dataInputStream = new DataInputStream(inputStream);
            int totalLen = messageData.length;
            int readLen = 0;

            while (readLen < totalLen) {
                MsgDataDTO msgData = new MsgDataDTO();
                // 读取消息头的 9 个字节
                byte[] headerBytes = new byte[MSG_HEADER_LEN];
                dataInputStream.read(headerBytes, 0, MSG_HEADER_LEN);
                readLen += MSG_HEADER_LEN;
                // 解析消息头
                int startSign = NumberToByteUtil.byte2ToUnsignedShort(headerBytes, 0);
                msgData.setStartSign(startSign);
                int msgType = headerBytes[MSG_TYPE_OF_BODY_START_LOCATION] & 0xFF;
                msgData.setMsgType(msgType);
                long timestamp = NumberToByteUtil.byte4ToInt(headerBytes, MSG_TIMESTAMP_START_LOCATION);
                msgData.setTimeStamp(timestamp);
                int lenOfBody = NumberToByteUtil.byte2ToUnsignedShort(headerBytes, MSG_LEN_OF_BODY_START_LOCATION);
                msgData.setLenOfBody(lenOfBody);
                // 读取消息体的字节数
                byte[] messageBodyBytes = new byte[lenOfBody];
                dataInputStream.read(messageBodyBytes, 0, lenOfBody);
                readLen += lenOfBody;
                // 解析消息体
                String messageBody = new String(messageBodyBytes, 0, lenOfBody, StandardCharsets.UTF_8);
                if (null == messageBody || messageBody.length() == 0) {
                    throw new ProtocolException(PROTOCOL_BODY_MESSAGE_MISSING);
                }
                msgData.setMsgBody(messageBody);
                result.add(msgData);
            }
            return result;
        } catch (IOException e) {
            log.error("parse client message occur error,error msg = {}", e.getMessage());
            throw new ProtocolException(PARSE_MESSAGE_OCCUR_ERROR, e);
        }
    }

    /**
     * 构建消息头
     *
     * @param msgType
     * @param lenOfBody
     * @return
     */
    public static byte[] buildMsgHeader(Integer msgType, Integer lenOfBody) {
        Assert.notNull(msgType, "Missing request type");
        Assert.notNull(lenOfBody, "Missing length of body");
        byte[] header = new byte[MSG_HEADER_LEN];
        byte[] bytes = NumberToByteUtil.unsignedShortToByte2(MSG_START_SIGN);
        System.arraycopy(bytes, 0, header, 0, bytes.length);
        header[MSG_TYPE_OF_BODY_START_LOCATION] = msgType.byteValue();
        long millisecond = new Date().getTime();
        int seconds = Integer.parseUnsignedInt(millisecond / 1000 + "");
        byte[] timeStampArray = NumberToByteUtil.intToByte4(seconds);
        System.arraycopy(timeStampArray, 0, header, MSG_TIMESTAMP_START_LOCATION, timeStampArray.length);
        byte[] lenOfBodyArray = NumberToByteUtil.unsignedShortToByte2(lenOfBody);
        System.arraycopy(lenOfBodyArray, 0, header, MSG_LEN_OF_BODY_START_LOCATION, lenOfBodyArray.length);
        return header;
    }

    /**
     * 构建消息
     *
     * @param msgType
     * @param body
     * @return
     */
    public static byte[] buildMsg(Integer msgType, String body) {
        byte[] bodyArray = body.getBytes(StandardCharsets.UTF_8);
        Integer lenOfBody = bodyArray.length;
        byte[] header = buildMsgHeader(msgType, lenOfBody);
        byte[] msg = new byte[MSG_HEADER_LEN + lenOfBody];
        System.arraycopy(header, 0, msg, 0, MSG_HEADER_LEN);
        System.arraycopy(bodyArray, 0, msg, MSG_BODY_START_LOCATION, bodyArray.length);
        return msg;
    }

    /**
     * 构建消息
     *
     * @param msgType
     * @param lenOfBody
     * @param body
     * @return
     */
    public static byte[] buildMsg(Integer msgType, Integer lenOfBody, byte[] body) {
        if (Objects.isNull(body) || body.length == 0) {
            throw new ProtocolException(PROTOCOL_BODY_MESSAGE_MISSING);
        }
        byte[] header = buildMsgHeader(msgType, lenOfBody);
        byte[] msg = new byte[MSG_HEADER_LEN + lenOfBody];
        System.arraycopy(header, 0, msg, 0, MSG_HEADER_LEN);
        System.arraycopy(body, 0, msg, MSG_BODY_START_LOCATION, body.length);
        return msg;
    }


    public static MsgBodyDTO parseBodyMsg(String body) throws JsonProcessingException {
        MsgBodyDTO msgBody = new MsgBodyDTO();
        if (!StringUtils.hasLength(body)) {
            return null;
        }
        String[] bodyArray = body.split(MSG_BODY_SEPARATOR);
        msgBody.setReqMethod(bodyArray[0]);
        if (bodyArray.length < 2) {
            return msgBody;
        }
        MsgBodyDTO param = parseReqParam(bodyArray);
        BeanUtils.copyProperties(param, msgBody);
        return msgBody;
    }

    private static MsgBodyDTO parseReqParam(String[] bodyArray) throws JsonProcessingException {
        JSONObject json = new JSONObject();
        for (int i = 0; i < bodyArray.length; i++) {
            if (bodyArray[i].indexOf("=") >= 0) {
                String[] paramsArray = bodyArray[i].split("=");
                if (StringUtils.hasLength(paramsArray[0])) {
                    json.put(paramsArray[0].trim(), paramsArray[1]);
                }
            }
        }
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        MsgBodyDTO param = objectMapper.readValue(json.toJSONString(), MsgBodyDTO.class);
        return param;
    }
}
