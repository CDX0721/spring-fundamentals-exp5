package cn.edu.xmu.javaee.restfulservermybatisplus.util;

import lombok.Data;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@Scope(value = "request")
@Data
public class RequestVariables {
    private Locale locale = Locale.CHINA;
}
