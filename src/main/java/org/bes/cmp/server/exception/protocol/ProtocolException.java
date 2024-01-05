package org.bes.cmp.server.exception.protocol;

import org.bes.cmp.server.enums.ProtocolErrorEnum;

public class ProtocolException extends RuntimeException {

    private String code;

    public ProtocolException(ProtocolErrorEnum protocolErrorEnum) {
        super(protocolErrorEnum.getMessage());
        this.code = protocolErrorEnum.getCode();
    }

    public ProtocolException(ProtocolErrorEnum protocolErrorEnum, Throwable cause) {
        super(protocolErrorEnum.getMessage(), cause);
        this.code = protocolErrorEnum.getCode();
    }

    public ProtocolException(String code, String message) {
        super(message);
        this.code = code;
    }

    public ProtocolException(String message) {
        super(message);
    }

    public ProtocolException(String message, Throwable cause) {
        super(message, cause);
    }

    public ProtocolException(Throwable cause) {
        super(cause);
    }
}
