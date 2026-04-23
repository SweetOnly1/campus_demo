package com.campus.share.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.admin")
public class AdminAccountProperties {

    private String account = "admin";
    private String password = "admin123456";
    private String fullName = "System Admin";
}
