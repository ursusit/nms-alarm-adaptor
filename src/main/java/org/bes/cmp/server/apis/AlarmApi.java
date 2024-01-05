package org.bes.cmp.server.apis;


import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.ChannelSftp;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import lombok.extern.slf4j.Slf4j;
import org.bes.cmp.server.conf.AlarmConfig;
import org.bes.cmp.server.conf.SftpConfig;
import org.bes.cmp.server.constant.AlarmConstant;
import org.bes.cmp.server.dto.AlarmDataDTO;
import org.bes.cmp.server.dto.MsgBodyDTO;
import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.dto.ResMsgDTO;
import org.bes.cmp.server.enums.MsgTypeEnum;
import org.bes.cmp.server.enums.RequestTypeEnum;
import org.bes.cmp.server.exception.api.ApiException;
import org.bes.cmp.server.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static org.bes.cmp.server.constant.AlarmConstant.AlarmFileConstant.CREATE_ALARM_FILE_DATA_SIZE;
import static org.bes.cmp.server.constant.AlarmConstant.AlarmFileConstant.NO_ALARM_DATA;
import static org.bes.cmp.server.constant.AlarmConstant.LoginConstant.USER_LOGIN_LIMIT;
import static org.bes.cmp.server.enums.ApiErrorEnum.*;

@Slf4j
@Component
public class AlarmApi {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private AlarmConfig alarmConfig;
    @Autowired
    private SftpConfig sftpConfig;

    /**
     * 用户登录和响应
     *
     * @param msg
     * @return
     */
    public void reqLoginAlarm(MsgDataDTO msg) throws IOException {
        log.info("#####收到登录的消息为：{}", JSON.toJSONString(msg));
        if (!StringUtils.hasLength(msg.getMsgBody())) {
            throw new ApiException(LOGIN_MISSING_BODY);
        }
        ResMsgDTO result = ResMsgDTO.builder()
                .reqMethod(RequestTypeEnum.ACK_LOGIN_ALARM.getReqMethod()).build();
        MsgBodyDTO msgBodyDTO = MsgHandleUtil.parseBodyMsg(msg.getMsgBody());
        Map<String, Object> users = alarmConfig.getUsers();
        boolean loginResult = true;
        if (!users.containsKey(msgBodyDTO.getUser())) {
            loginResult = false;
            result.setResult(ResMsgDTO.ResultEnum.FAIL);
            result.setResDesc(AlarmConstant.LoginConstant.LONG_USER_NOT_EXIST);
        }
        if (users.containsKey(msgBodyDTO.getUser()) && !users.get(msgBodyDTO.getUser()).toString().equalsIgnoreCase(msgBodyDTO.getKey())) {
            loginResult = false;
            result.setResult(ResMsgDTO.ResultEnum.FAIL);
            result.setResDesc(AlarmConstant.LoginConstant.LONG_USER_KEY_ERROR);
        }
        Map<String, Integer> map = null;
        synchronized (this) {
            try {
                map = JsonUtil.readJsonFile(getUserLoginErrorFilePath(), Map.class);
            } catch (Exception e) {
                log.error("没有解析到记录用户登录的日志文件！");
                map = new ConcurrentHashMap<>();
            }
            if (!loginResult) {
                if (map.containsKey(msgBodyDTO.getUser())) {
                    if (map.get(msgBodyDTO.getUser()) < USER_LOGIN_LIMIT) {
                        map.put(msgBodyDTO.getUser(), map.get(msgBodyDTO.getUser()) + 1);
                    } else {
                        result.setResDesc(AlarmConstant.LoginConstant.LOCK_USER);
                    }
                } else {
                    map.put(msgBodyDTO.getUser(), 1);
                }
            } else {
                SendMessageUtil.put(msg.getClientId(), msg.getCtx());
                result.setResult(ResMsgDTO.ResultEnum.SUCC);
                result.setResDesc(AlarmConstant.LoginConstant.LONG_USER_SUCCESS);
                map.put(msgBodyDTO.getUser(), 0);
            }
            JsonUtil.createJsonFile(map, getUserLoginErrorFilePath());
        }

        String bodyString = result.toBodyString();
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_LOGIN_ALARM.getCode(), bodyString);
        ByteBuf buf = Unpooled.copiedBuffer(bytes);
        if (msg.getCtx().channel().isActive()) {
            ChannelFuture channelFuture = msg.getCtx().channel().writeAndFlush(buf);//发送登录成功或者失败的ack
            boolean success = channelFuture.isSuccess();
            log.info("#####登录结果，消息发送是否成功：{}，发送的信息为：{}", success, bodyString);
        }

        // TODO 发送实时信息
        if (!loginResult) {
            return;
        }
        if (MsgTypeEnum.MSG.getCode().equalsIgnoreCase(msgBodyDTO.getType())) {
            // 实时消息
            List<AlarmDataDTO> alarmData = AlarmData.getAlarmData();
            realTimeAlarm(alarmData);
        } else {
            // 文件类型
        }
    }

    private String getUserLoginErrorFilePath() {
        String projectRoot = System.getProperty("user.dir");
        String realPath = projectRoot.concat(File.separator).concat(AlarmConstant.LoginConstant.LONG_USER_COUNT_FILE_PATH).concat(File.separator)
                .concat(AlarmConstant.LoginConstant.LONG_USER_COUNT_FILE_NAME);
        return realPath;
    }

    /**
     * 实时告警
     */
    public void realTimeAlarm(List<AlarmDataDTO> alarmData, String clientId) {
        if (CollectionUtils.isEmpty(alarmData)) {
            return;
        }
        for (AlarmDataDTO alarmDataOne : alarmData) {
            byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REAL_TIME_ALARM.getCode(), JSON.toJSONString(alarmDataOne));
            log.info("#####发送实时告警,消息内容为： " + new String(bytes));
            if (StringUtils.hasLength(clientId)) {
                SendMessageUtil.sendMsgToOne(clientId, bytes);
            } else {
                SendMessageUtil.sendMsgToAll(bytes);
            }
        }
    }


    /**
     * 实时告警
     */
    public void realTimeAlarm(List<AlarmDataDTO> alarmData) {
        realTimeAlarm(alarmData, null);
    }


    /**
     * 消息方式同步告警请求
     *
     * @param msg
     */
    public void reqSyncAlarmMsg(MsgDataDTO msg) throws IOException {
        log.info("#####客户端请求以消息的方式同步告警，请求参数为：{}", JSON.toJSONString(msg));
        if (!StringUtils.hasLength(msg.getMsgBody())) {
            throw new ApiException(REQ_SYNC_ALARM_MSG_MISSING_BODY);
        }
        MsgBodyDTO msgBodyDTO = MsgHandleUtil.parseBodyMsg(msg.getMsgBody());
        Integer alarmSeq = msgBodyDTO.getAlarmSeq();
        // 响应登录ack
        ResMsgDTO result = ResMsgDTO.builder()
                .reqMethod(RequestTypeEnum.ACK_SYNC_ALARM_MSG.getReqMethod())
                .result(ResMsgDTO.ResultEnum.SUCC)
                .reqId(msgBodyDTO.getReqId())
                .resDesc("成功！").build();
        List<AlarmDataDTO> alarmData = AlarmData.getAlarmData();
        Optional<AlarmDataDTO> first = alarmData.stream().filter(alarm -> alarmSeq == alarm.getAlarmSeq()).findFirst();
        if (!first.isPresent()) {
            result.setResult(ResMsgDTO.ResultEnum.FAIL);
            result.setResDesc("未找到相关的告警！");
            String bodyString = result.toBodyString();
            log.info("#####服务器端响应消息的方式同步告警，响应参数为：{}", JSON.toJSONString(bodyString));
            byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_SYNC_ALARM_MSG.getCode(), bodyString);
            SendMessageUtil.sendMsgToAll(bytes);
            return;
        }

        String bodyString = result.toBodyString();
        log.info("#####服务器端响应消息的方式同步告警，响应参数为：{}", JSON.toJSONString(bodyString));
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_SYNC_ALARM_MSG.getCode(), bodyString);
        SendMessageUtil.sendMsgToOne(msg.getClientId(), bytes);

        realTimeAlarm(alarmData, msg.getClientId());
    }

    /**
     * 心跳消息
     *
     * @param msg
     */
    public void reqHeartBeat(MsgDataDTO msg) throws IOException {
        log.info("#####客户端发来心跳消息，消息的参数为：{}", JSON.toJSONString(msg));
        if (!StringUtils.hasLength(msg.getMsgBody())) {
            throw new ApiException(REQ_SYNC_ALARM_MSG_MISSING_BODY);
        }
        MsgBodyDTO msgBodyDTO = MsgHandleUtil.parseBodyMsg(msg.getMsgBody());

        ResMsgDTO result = ResMsgDTO.builder()
                .reqMethod(RequestTypeEnum.ACK_HEART_BEAT.getReqMethod())
                .result(ResMsgDTO.ResultEnum.SUCC)
                .reqId(msgBodyDTO.getReqId())
                .resDesc("成功！").build();
        String bodyString = result.toBodyString();
        log.info("#####服务器端响应心跳消息，消息的内容为：{}", JSON.toJSONString(bodyString));
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_HEART_BEAT.getCode(), bodyString);
        // TODO 更新对应client链接的状态
        SendMessageUtil.sendMsgToOne(msg.getClientId(), bytes);
    }

    /**
     * 心跳消息
     *
     * @param msg
     */
    public void closeConnAlarm(MsgDataDTO msg) throws IOException {
        log.info("#####客户端请求关闭连接，消息的参数为：{}", JSON.toJSONString(msg));
        if (!StringUtils.hasLength(msg.getMsgBody())) {
            throw new ApiException(REQ_SYNC_ALARM_MSG_MISSING_BODY);
        }
        if (RequestTypeEnum.CLOSE_CONN_ALARM.getCode() == msg.getMsgType()) {
            SendMessageUtil.remove(msg.getClientId());
        }
    }


    /**
     * 文件方式同步告警请求
     *
     * @param msg
     */
    public void reqSyncAlarmFile(MsgDataDTO msg) throws IOException, ParseException {
        if (!StringUtils.hasLength(msg.getMsgBody())) {
            throw new ApiException(REQ_SYNC_ALARM_File_MISSING_BODY);
        }
        MsgBodyDTO msgBodyDTO = MsgHandleUtil.parseBodyMsg(msg.getMsgBody());
        ResMsgDTO result = ResMsgDTO.builder()
                .reqMethod(RequestTypeEnum.ACK_SYNC_ALARM_FILE.getReqMethod())
                .result(ResMsgDTO.ResultEnum.SUCC)
                .reqId(msgBodyDTO.getReqId())
                .resDesc("成功！").build();
        String bodyString = result.toBodyString();
        List<AlarmDataDTO> alarmData = AlarmData.getAlarmData();
        if (CollectionUtils.isEmpty(alarmData)) {
            result.setResult(ResMsgDTO.ResultEnum.FAIL);
            result.setResDesc(NO_ALARM_DATA);
            byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_SYNC_ALARM_FILE.getCode(), bodyString);
            SendMessageUtil.sendMsgToOne(msg.getClientId(), bytes);
            return;
        }
        result.setResult(ResMsgDTO.ResultEnum.SUCC);
        result.setResDesc("成功");
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_SYNC_ALARM_FILE.getCode(), bodyString);
        SendMessageUtil.sendMsgToOne(msg.getClientId(), bytes);

        List<String> remoteFile = createFileAndUpload(alarmData);

        //TODO 同步告警请求的响应消息
        ResMsgDTO fileResult = ResMsgDTO.builder()
                .reqMethod(RequestTypeEnum.ACK_SYNC_ALARM_FILE_RESULT.getReqMethod())
                .result(ResMsgDTO.ResultEnum.SUCC)
                .reqId(msgBodyDTO.getReqId())
                .files(remoteFile)
                .resDesc("成功").build();
        String fileBodyString = fileResult.toBodyString();
        byte[] fileBodyResult = MsgHandleUtil.buildMsg(RequestTypeEnum.ACK_SYNC_ALARM_FILE_RESULT.getCode(), fileBodyString);
        SendMessageUtil.sendMsgToOne(msg.getClientId(), fileBodyResult);
    }

    private String buildSftpFilePath(String remoteFile) {
        StringBuilder str = new StringBuilder();
        str.append("sftp://").append(sftpConfig.getAddress()).append(":").append(sftpConfig.getPort()).append(remoteFile);
        return str.toString();
    }

    private List<String> createFileAndUpload(List<AlarmDataDTO> alarmData) throws IOException, ParseException {
        List<String> result = new ArrayList<>();
        List<List<AlarmDataDTO>> partition = CollectionUtil.partition(alarmData, CREATE_ALARM_FILE_DATA_SIZE);
        for (List<AlarmDataDTO> data : partition) {
            String projectRoot = System.getProperty("user.dir");
            String fileName = buildFileName(data);
            String filePath = projectRoot.concat(File.separator).concat(AlarmConstant.AlarmFileConstant.ALARM_FILE_BASE_DIR).concat(File.separator).concat(fileName);
            JsonUtil.createJsonFile(data, filePath);
            String remoteFile = null;
            try {
                remoteFile = sftpConfig.getBaseDir().concat("/").concat(fileName);
                ChannelSftp channelSftp = SftpUtil.getChannelSftp(sftpConfig.getAddress(), sftpConfig.getPort(), sftpConfig.getUser(), sftpConfig.getPassword());
                SftpUtil.upload(channelSftp, filePath, remoteFile);
            } catch (Exception e) {
                log.error("将日志文件上传到sftp上时发生异常，异常信息为：", e);
                continue;
            }
            result.add(buildSftpFilePath(remoteFile));
        }
        return result;
    }

    private String buildFileName(List<AlarmDataDTO> alarmData) throws ParseException {
        // fileName 命名规则  固定目录/开始时间/告警开始序号/结束时间/告警结束序号.txt
        List<AlarmDataDTO> collect = alarmData.stream().sorted(Comparator.comparing(AlarmDataDTO::getAlarmSeq)).collect(Collectors.toList());
        AlarmDataDTO minAlarm = collect.get(0);
        AlarmDataDTO maxAlarm = collect.get(collect.size() - 1);
        StringBuilder str = new StringBuilder();
        str.append(DateUtil.formatDate(DateUtil.parse(minAlarm.getEventTime(), "yyyy-MM-dd HH:mm:ss"), "yyyyMMddHHmmss"))
                .append("-").append(minAlarm.getAlarmSeq()).append("-")
                .append(DateUtil.formatDate(DateUtil.parse(maxAlarm.getEventTime(), "yyyy-MM-dd HH:mm:ss"), "yyyyMMddHHmmss"))
                .append("-").append(maxAlarm.getAlarmSeq()).append(".txt");
        return str.toString();
    }


}
