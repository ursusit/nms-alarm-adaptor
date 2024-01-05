package org.bes.cmp.server.apis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bes.cmp.server.dto.AlarmDataDTO;

import java.util.List;

public class AlarmData {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final String alarmData = "[\n" +
            "\t{\n" +
            "\t\t\"alarmSeq\": 2,\n" +
            "\t\t\"alarmTitle\": \"admission-hook-56b7ffbbc6-7bskb,17a2772335125670\",\n" +
            "\t\t\"alarmStatus\": 1,\n" +
            "\t\t\"alarmType\": \"FailedScheduling\",\n" +
            "\t\t\"origSeverity\": 4,\n" +
            "\t\t\"eventTime\": \"2023-12-20 14:43:22\",\n" +
            "\t\t\"alarmId\": \"4cbc8c7d-2fb5-4d98-a8e2-35ad2bc116b2\",\n" +
            "\t\t\"specificProblemID\": \"\",\n" +
            "\t\t\"specificProblem\": \"FailedScheduling\",\n" +
            "\t\t\"neUID\": \"待确定\",\n" +
            "\t\t\"neName\": \"待确定\",\n" +
            "\t\t\"neType\": \"待 确定\",\n" +
            "\t\t\"objectUID\": \"待确定\",\n" +
            "\t\t\"objectName\": \"待确定\",\n" +
            "\t\t\"objectType\": \"待确定\",\n" +
            "\t\t\"locationInfo\": \"待确定\",\n" +
            "\t\t\"addInfo\": \"0/1 nodes are available: 1 node(s) had untolerated tain [node.kubernetes.io/not-read:]\"\n" +
            "\t},\n" +
            "\t{\n" +
            "\t\t\"alarmSeq\": 3,\n" +
            "\t\t\"alarmTitle\": \"calico-kube-controllers-69bd<75486-5k2z1,1782772333761391\",\n" +
            "\t\t\"alarmStatus\": 1,\n" +
            "\t\t\"alarmType\": \"FailedScheduling\",\n" +
            "\t\t\"origSeverity\": 4,\n" +
            "\t\t\"eventTime\": \"2023-12-20 14:43:22\",\n" +
            "\t\t\"alarmId\": \"1r577804-4656-4F52-;207-65797FF12e40#\",\n" +
            "\t\t\"specificProblemID\": \"\",\n" +
            "\t\t\"specificProblem\": \"FailedScheduling\",\n" +
            "\t\t\"neUID\": \"待确定\",\n" +
            "\t\t\"neName\": \"待确定\",\n" +
            "\t\t\"neType\": \"待确定\",\n" +
            "\t\t\"objectUID\": \"待确定\",\n" +
            "\t\t\"objectName\": \"待确定\",\n" +
            "\t\t\"objectType\": \"待确定\",\n" +
            "\t\t\"locationInfo\": \"待确定\",\n" +
            "\t\t\"addInfo\": \"0/1 nodes are available: 1 node(s) had untolerated tain [node.kubernetes.io/not-read:]\"\n" +
            "\t}\n" +
            "]";


    public static List<AlarmDataDTO> getAlarmData() throws JsonProcessingException {
        List<AlarmDataDTO> list = objectMapper.readValue(alarmData, new TypeReference<List<AlarmDataDTO>>() {});
        return list;
    }
}
