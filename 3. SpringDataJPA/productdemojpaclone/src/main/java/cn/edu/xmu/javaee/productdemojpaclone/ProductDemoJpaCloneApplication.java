package cn.edu.xmu.javaee.productdemojpaclone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.javaee.productdemojpaclone"})
public class ProductDemoJpaCloneApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductDemoJpaCloneApplication.class, args);
    }

}
