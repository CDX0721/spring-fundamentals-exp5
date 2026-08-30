package cn.edu.xmu.javaee.productwebflux.config;

import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import java.util.*;

@Configuration
@EnableR2dbcRepositories
public class WebFluxConfig extends AbstractR2dbcConfiguration {

    @Override
    public ConnectionFactory connectionFactory() {
        return ConnectionFactories.get("r2dbc:mysql://mysql:3306/oomall_demo?serverTimezone=Asia/Shanghai");
    }

    @Override
    protected Collection<String> getMappingBasePackages() {
        return List.of("cn.edu.xmu.javaee.productwebflux.mapper.po");
    }

}
