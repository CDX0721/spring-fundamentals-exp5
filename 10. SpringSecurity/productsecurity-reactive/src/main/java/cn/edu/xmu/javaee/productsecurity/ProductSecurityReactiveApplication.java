package cn.edu.xmu.javaee.productsecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WebFlux + R2DBC 商品安全后端入口。
 */
@SpringBootApplication
public class ProductSecurityReactiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductSecurityReactiveApplication.class, args);
    }
}
