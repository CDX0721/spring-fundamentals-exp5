package cn.edu.xmu.javaee.productdemojpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.javaee.productdemojpa"})
public class ProductDemoJpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductDemoJpaApplication.class, args);
    }

}
