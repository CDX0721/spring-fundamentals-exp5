package cn.edu.xmu.javaee.productdemojpaclone.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("productdemojpa")
@Data
public class ApplicationConfig {

    private String jpa = "separate";
}
