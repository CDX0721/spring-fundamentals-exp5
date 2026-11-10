package cn.edu.xmu.javaee.productdemo.common;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class ApiMessages {

    private final MessageSource messageSource;

    public ApiMessages(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String get(ReturnNo code, Object... args) {
        return messageSource.getMessage(code.name(), args, code.name(), LocaleContextHolder.getLocale());
    }
}