package org.bes.cmp.server.enums;

public enum MsgTypeEnum {
    MSG("msg", "实时消息"),
    FTP("ftp", "文件消息");

    MsgTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    private String code;
    private String desc;
}
