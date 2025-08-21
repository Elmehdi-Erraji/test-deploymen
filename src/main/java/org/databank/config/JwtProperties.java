package org.databank.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "mySecretKey-make-this-at-least-32-characters-long-for-security";
    private long expiration = 86400000L; // 24 hours
    private long refreshExpiration = 604800000L; // 7 days
}