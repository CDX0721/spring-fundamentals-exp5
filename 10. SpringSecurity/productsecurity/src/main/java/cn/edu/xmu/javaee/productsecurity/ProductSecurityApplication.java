package cn.edu.xmu.javaee.productsecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 独立商品安全工程启动类，只扫描本工程组件。
 */
@SpringBootApplication
public class ProductSecurityApplication {

    public static void main(String[] args) {
        // 启动 Spring Boot 应用。
        SpringApplication.run(ProductSecurityApplication.class, args);
    }
}
