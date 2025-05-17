package cn.edu.xmu.javaee.restfulservermybatis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("restfulservermybatis")
@Data
public class ApplicationConfig {

    private String mybatis = "auto";
}
