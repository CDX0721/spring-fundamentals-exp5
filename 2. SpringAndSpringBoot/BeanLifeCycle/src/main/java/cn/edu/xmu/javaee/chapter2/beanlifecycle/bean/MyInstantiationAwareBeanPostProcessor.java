package cn.edu.xmu.javaee.chapter2.beanlifecycle.bean;

import cn.edu.xmu.javaee.chapter2.beanlifecycle.config.ApplicationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.InstantiationAwareBeanPostProcessor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

/**
 * @author: Ming Qiu
 * @date: Created in 21:04 2020/7/31
 **/
@Component
public class MyInstantiationAwareBeanPostProcessor implements InstantiationAwareBeanPostProcessor {

    private final Logger log = LoggerFactory.getLogger(MyInstantiationAwareBeanPostProcessor.class);
    private final MessageSource messageSource;

    private final ApplicationConfig config;

    public MyInstantiationAwareBeanPostProcessor(MessageSource messageSource, ApplicationConfig config) {
        this.messageSource = messageSource;
        this.config = config;
    }

    //在Bean对象实例化前调用
    @Override
    public Object postProcessBeforeInstantiation(Class<?> beanClass, String beanName) throws BeansException {
        //仅对容器中的person bean处理
        log.info(messageSource.getMessage("postProcessBeforeInstantiation",new Object[] {"MyInstantiationAwareBeanPostProcessor",beanName}, "property postProcessBeforeInitialization not exist", config.getLocale()));
        return null;
    }

    //在Bean对象实例化后调用（如调用构造器之后调用）
    @Override
    public boolean postProcessAfterInstantiation(Object bean, String beanName) throws BeansException {
        //仅对容器中的person bean处理
        log.info(messageSource.getMessage("postProcessAfterInstantiation",new Object[] {"MyInstantiationAwareBeanPostProcessor",beanName}, "property postProcessBeforeInitialization not exist", config.getLocale()));
        return true;
    }

}
