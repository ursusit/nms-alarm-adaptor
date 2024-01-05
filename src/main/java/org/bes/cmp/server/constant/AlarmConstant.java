package org.bes.cmp.server.constant;

import java.io.File;

public class AlarmConstant {


    public static class LoginConstant {
        public static final short USER_LOGIN_LIMIT = 3;
        public static final String LONG_USER_NOT_EXIST = "user does not exist!";
        public static final String LONG_USER_KEY_ERROR = "user key error!";
        public static final String LONG_USER_SUCCESS = "user login success";
        public static final String LONG_USER_COUNT_FILE_PATH = "tmp";
        public static final String LONG_USER_COUNT_FILE_NAME = "user-login-error.json";
        public static final String LOCK_USER = "If the number of consecutive login failures exceeds 3, the account will be locked";
    }

    public static class AlarmFileConstant {
        public static final String ALARM_FILE_BASE_DIR = "data" + File.separator + "file";
        public static final String NO_ALARM_DATA ="No alarm data";
        public static final Integer CREATE_ALARM_FILE_DATA_SIZE =1000;
    }
}
