package cn.edu.xmu.javaee.restfulservermybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.javaee.restfulservermybatis"})
@MapperScan("cn.edu.xmu.javaee.restfulservermybatis.mapper")
public class RestFulServerMyBatisApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestFulServerMyBatisApplication.class, args);
	}

}
