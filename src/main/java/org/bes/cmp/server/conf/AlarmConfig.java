package org.bes.cmp.server.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "alarm")
public class AlarmConfig {

   private Map<String,Object> users = new HashMap<>();

   private Long beatTimeout;
}
