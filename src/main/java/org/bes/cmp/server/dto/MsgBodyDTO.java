package org.bes.cmp.server.dto;

import lombok.Data;

@Data
public class MsgBodyDTO {
    /**
     * 请求方法
     */
    private String reqMethod;
    /**
     * 用户名
     */
    private String user;
    /**
     * 用户密码
     */
    private String key;
    /**
     * 类型：msg 实时同步；ftp 文件同步信息
     */
    private String type;

    /**
     * 请求ID
     */
    private String reqId;

    /**
     * 消息序号
     */
    private Integer alarmSeq;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 对于syncSource=0的情况：取告警发生的时间，即告警本身的event_time；
     * 对于syncSource=1的情况：取北向接口记录日志流水的时间。
     */
    private String syncSource;
}
