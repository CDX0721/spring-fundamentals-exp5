package cn.edu.xmu.javaee.chapter3.restfulserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * @author Ming Qiu
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class RestFulServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestFulServerApplication.class, args);
	}

}
