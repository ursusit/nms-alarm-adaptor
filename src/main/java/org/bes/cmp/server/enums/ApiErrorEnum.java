package org.bes.cmp.server.enums;

import java.util.Objects;

public enum ApiErrorEnum {
    NOT_FOUND_METHOD("30001", "not found method {0}"),
    LOGIN_MISSING_BODY("30002","The login interface is missing a body"),
    MISSING_RED_METHOD("30003","Build return result missing request method!"),
    REQ_SYNC_ALARM_MSG_MISSING_BODY("30004","Request sync alarm msg missing body"),
    REQ_SYNC_ALARM_File_MISSING_BODY("30005","Request sync alarm file missing body");

    ;

    private String code;
    private String message;

    ApiErrorEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage(Object... objects) {
        if (Objects.nonNull(objects) && objects.length > 0) {
            return replacePlaceholders(message, objects);
        }
        return message;
    }

    private String replacePlaceholders(String input, Object[] replacements) {
        for (int i = 0; i < replacements.length; i++) {
            if (Objects.nonNull(replacements[i])) {
                input = input.replace("{" + i + "}", replacements[i].toString());
            }
        }
        return input;
    }
}
