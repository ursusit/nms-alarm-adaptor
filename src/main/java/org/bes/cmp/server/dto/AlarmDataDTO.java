package org.bes.cmp.server.dto;

import lombok.Data;

@Data
public class AlarmDataDTO {

    private Integer alarmSeq;
    private String alarmTitle;
    private Integer alarmStatus;
    private String alarmType;
    private Integer origSeverity;
    private String eventTime;
    private String alarmId;
    private String specificProblemID;
    private String specificProblem;
    private String neUID;
    private String neName;
    private String neType;
    private String objectUID;
    private String objectName;
    private String objectType;
    private String locationInfo;
    private String addInfo;
}
