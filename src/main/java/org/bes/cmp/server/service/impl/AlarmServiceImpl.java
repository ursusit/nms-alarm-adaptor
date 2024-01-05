package org.bes.cmp.server.service.impl;

import com.alibaba.fastjson.JSON;
import org.bes.cmp.server.dto.Alarm;
import org.bes.cmp.server.dto.AlarmDataDTO;
import org.bes.cmp.server.mapper.AlarmMapper;
import org.bes.cmp.server.service.AlarmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class AlarmServiceImpl implements AlarmService {

    private static final Logger logger = LoggerFactory.getLogger(AlarmServiceImpl.class);
    @Autowired
    private AlarmMapper alarmMapper;
    @Autowired
    private ResourceLoader resourceLoader;

    @Override
    public List<AlarmDataDTO> getCmpAlarms() {


        AlarmDataDTO  alarmDataDTO = new AlarmDataDTO();
        alarmDataDTO.setAlarmId("");

        return null;
    }


    private List<Alarm> toAlarmList(List<AlarmDataDTO> cmpAlarms) {
        List<Alarm> list = new ArrayList<>();
        cmpAlarms.forEach(item -> {
            Alarm alarm = new Alarm();
            alarm.setAlarmId(item.getAlarmId());
            alarm.setAlarmTime(item.getEventTime());
            alarm.setAlarmId(JSON.toJSON(item).toString());
            list.add(alarm);
        });
        return list;
    }

    @Override
    public void saveAlarms(List<AlarmDataDTO> cmpAlarms) {
        List<Alarm> list = toAlarmList(cmpAlarms);
        alarmMapper.insertAlarm(list);
    }


    @Override
    public void persistAlarm(List<AlarmDataDTO> cmpAlarms) {
        List<Alarm> list = toAlarmList(cmpAlarms);
        String inserSql = "insert into alarm (alarmId,alarmTime,alarmInfo) values ('%s','%s','%s'); \n";
        Resource resource = resourceLoader.getResource("classpath:data.sql");
        File file = null;
        try {
            file = resource.getFile();
        } catch (IOException e) {
            logger.error("persistAlarm failed, {}", e.getMessage());
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Alarm alarm : list) {
            stringBuilder.append(String.format(inserSql, alarm.getAlarmId(), alarm.getAlarmTime(), alarm.getAlarmInfo()));
        }
        try (FileWriter fileWriter = new FileWriter(file.getPath(), true)) {
            fileWriter.append(stringBuilder.toString());
        } catch (Exception e) {
            logger.error("persistAlarm failed, {}", e.getMessage());
        }


    }
}
