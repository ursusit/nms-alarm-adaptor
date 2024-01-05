package org.bes.cmp.server.mapper;


import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.bes.cmp.server.dto.Alarm;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlarmMapper {

    @Select("select * from alarm where seqId != -1")
    List<Alarm> queryAlarm();


    @Insert(" <script>  insert into alarm (alarmId,alarmTime,alarmInfo) \n" +
            "        VALUES\n" +
            "        <foreach collection=\"alarms\" index=\"\" item=\"alarm\" separator=\",\">\n" +
            "            (#{alarm.alarmId},\n" +
            "            #{alarm.alarmTime},\n" +
            "            #{alarm.alarmInfo} )\n" +
            "        </foreach>\n </script>")
    void insertAlarm(List<Alarm> alarms);

}
