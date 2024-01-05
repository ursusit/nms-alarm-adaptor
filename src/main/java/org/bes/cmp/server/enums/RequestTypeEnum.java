package org.bes.cmp.server.enums;

public enum RequestTypeEnum {
    REAL_TIME_ALARM(0, "realTimeAlarm", "实时告警上报接口"),
    REQ_LOGIN_ALARM(1, "reqLoginAlarm", "登录接口"),
    ACK_LOGIN_ALARM(2, "ackLoginAlarm", "登录响应接口"),
    REQ_SYNC_ALARM_MSG(3, "reqSyncAlarmMsg", "消息方式同步告警请求"),
    ACK_SYNC_ALARM_MSG(4, "ackSyncAlarmMsg", "消息方式同步告警响应"),
    REQ_SYNC_ALARM_FILE(5, "reqSyncAlarmFile", "文件方式同步告警请求"),
    ACK_SYNC_ALARM_FILE(6, "ackSyncAlarmFile", "文件方式同步告警响应"),
    ACK_SYNC_ALARM_FILE_RESULT(7, "ackSyncAlarmFileResult", "文件方式同步告警请求的响应消息"),
    REQ_HEART_BEAT(8, "reqHeartBeat", "心跳请求"),
    ACK_HEART_BEAT(9, "ackHeartBeat", "心跳请求响应"),
    CLOSE_CONN_ALARM(10, "closeConnAlarm", "关闭链接");

    RequestTypeEnum(Integer code, String reqMethod, String desc) {
        this.code = code;
        this.reqMethod = reqMethod;
        this.desc = desc;
    }

    private Integer code;
    private String reqMethod;
    private String desc;

    public Integer getCode() {
        return code;
    }

    public String getReqMethod() {
        return reqMethod;
    }

    public static RequestTypeEnum getRequestTypeByCode(Integer code) {
        for (RequestTypeEnum requestTypeEnum : RequestTypeEnum.values()) {
            if (requestTypeEnum.getCode() == code) {
                return requestTypeEnum;
            }
        }
        return null;
    }

    public static RequestTypeEnum getRequestTypeByReqMethod(String reqMethod) {
        for (RequestTypeEnum requestTypeEnum : RequestTypeEnum.values()) {
            if (requestTypeEnum.getReqMethod().equalsIgnoreCase(reqMethod)) {
                return requestTypeEnum;
            }
        }
        return null;
    }

}
