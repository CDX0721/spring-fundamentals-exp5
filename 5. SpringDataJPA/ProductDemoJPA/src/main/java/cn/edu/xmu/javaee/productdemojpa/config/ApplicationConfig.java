package cn.edu.xmu.javaee.productdemojpa.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("restfulserverjpa")
@Data
public class ApplicationConfig {

    private String jpa = "separate";
}
