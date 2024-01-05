package org.bes.cmp.server.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sftp")
public class SftpConfig {
    private String address;
    private Integer port;
    private String user;
    private String password;
    private String baseDir;
}
