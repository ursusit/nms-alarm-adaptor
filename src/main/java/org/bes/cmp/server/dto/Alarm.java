package org.bes.cmp.server.dto;


import lombok.Data;


@Data
public class Alarm {

    private  int  seqId;

    private  String alarmId;

    private  String alarmTime;

    private  String  alarmInfo;

}
