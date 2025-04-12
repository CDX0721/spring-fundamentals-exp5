package cn.edu.xmu.javaee.core.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("restfulservermybatis")
@Getter
public class ApplicationConfig {

    private String mybatis = "auto";
}
