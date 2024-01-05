package org.bes.cmp.server.schedule;


import org.bes.cmp.server.dto.AlarmDataDTO;
import org.bes.cmp.server.service.AlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SyncAlarm {

    @Autowired
    private AlarmService alarmService;

    @Scheduled(cron = "${alarm.cron:0/1 * * * * ？}")
    private  void syncAlarm(){

        List<AlarmDataDTO> cmpAlarms = alarmService.getCmpAlarms();


        //1.todo 发送告警


        //2.todo 持久化告警
    }
}
