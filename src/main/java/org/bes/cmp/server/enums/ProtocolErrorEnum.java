package org.bes.cmp.server.enums;

public enum ProtocolErrorEnum {
    PROTOCOL_MESSAGE_MISSING("20001", "Protocol message missing!"),
    PROTOCOL_BODY_MESSAGE_MISSING("20002","Missing body message!"),
    PARSE_MESSAGE_OCCUR_ERROR("20003","parse message occur error!"),
    MESSAGE_MISSING_MSG_TYPE("20004","Missing message type"),

    ;


    private String code;
    private String message;

    ProtocolErrorEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
