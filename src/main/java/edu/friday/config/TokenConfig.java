package edu.friday.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "app.token") // 绑定 app.token 下的配置项
public class TokenConfig {
    // Getter 和 Setter 方法
    private String header;
    private String secret;
    private long expiration;
    private String prefix;
    private String issuer;

}
