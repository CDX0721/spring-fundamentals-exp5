package cn.edu.xmu.javaee.restfulservervalid;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * @author Ming Qiu
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class}, scanBasePackages = {"cn.edu.xmu.javaee.core", "cn.edu.xmu.javaee.restfulservervalid"})
public class RestFulServerValidApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestFulServerValidApplication.class, args);
	}

}
