package cn.edu.xmu.javaee.restfulserverjpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.javaee.restfulserverjpa"})
public class RestFulServerJpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestFulServerJpaApplication.class, args);
    }

}
