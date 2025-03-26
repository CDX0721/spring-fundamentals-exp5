package cn.edu.xmu.javaee.chapter3.restfulserver.util;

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
