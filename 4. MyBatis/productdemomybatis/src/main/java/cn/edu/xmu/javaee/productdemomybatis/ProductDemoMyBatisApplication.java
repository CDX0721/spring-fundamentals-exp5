package cn.edu.xmu.javaee.productdemomybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.javaee.productdemomybatis"})
@MapperScan("cn.edu.xmu.javaee.productdemomybatis.mapper")
public class ProductDemoMyBatisApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProductDemoMyBatisApplication.class, args);
	}

}
