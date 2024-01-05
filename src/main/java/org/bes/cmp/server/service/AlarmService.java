package org.bes.cmp.server.service;

import org.bes.cmp.server.dto.AlarmDataDTO;

import java.util.List;

public interface AlarmService {

  List<AlarmDataDTO>  getCmpAlarms ();

  void saveAlarms(List<AlarmDataDTO> cmpAlarms);

  void persistAlarm(List<AlarmDataDTO> cmpAlarms);
}
