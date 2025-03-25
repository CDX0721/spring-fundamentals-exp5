package cn.edu.xmu.javaee.chapter1.beanlifecycle.bean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@Scope(value = "singleton")
public class WePayAdaptor implements PayAdaptor {
    private final Logger log = LoggerFactory.getLogger(WePayAdaptor.class);

    private final MessageSource messageSource;

    public WePayAdaptor(MessageSource messageSource) {
        this.messageSource = messageSource;
        log.info(messageSource.getMessage("constructor", new Object[] {"WepayAdaptor"}, "property constructor not exist", Locale.ENGLISH));
    }

    @Override
    public String toString() {
        return "WePayAdaptor{}";
    }
}
