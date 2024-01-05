package org.bes.cmp.server.nettyserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AlarmRunner  implements CommandLineRunner {

    @Autowired
    private  AlarmServer  alarmServer;

    @Override
    public void run(String... args) throws Exception {
        alarmServer.startAlarmSever();
    }
}
