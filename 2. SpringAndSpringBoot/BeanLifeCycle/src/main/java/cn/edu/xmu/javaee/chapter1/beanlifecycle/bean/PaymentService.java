package cn.edu.xmu.javaee.chapter1.beanlifecycle.bean;

import cn.edu.xmu.javaee.chapter1.beanlifecycle.config.ApplicationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.MessageSource;

import java.util.Locale;

/**
 * @author: Ming Qiu
 * @date: Created in 21:14 2020/7/31s
 **/
public class PaymentService implements BeanNameAware, BeanFactoryAware,
        ApplicationContextAware, InitializingBean, DisposableBean {

    private final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final MessageSource messageSource;

    private final PayAdaptor alipayAdaptor;

    private final ApplicationConfig config;

    public PaymentService(PayAdaptor alipayAdaptor, ApplicationConfig config, MessageSource messageSource)
    {
        this.messageSource = messageSource;
        this.alipayAdaptor = alipayAdaptor;
        this.config = config;
        log.info(messageSource.getMessage("constructor", new Object[] {"PaymentService"}, "property constructor not exist", config.getLocale()));
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        log.info(messageSource.getMessage("setBeanFactory",new Object[] {"PaymentService"}, "property setBeanFactory not exist", config.getLocale()));
    }

    @Override
    public void setBeanName(String name) {
        log.info(messageSource.getMessage("setBeanName",new Object[] {"PaymentService"}, "property setBeanName not exist", config.getLocale()));
    }

    @Override
    public void destroy() throws Exception {
        log.info(messageSource.getMessage("destroy",new Object[] {"PaymentService"}, "property destroy not exist", config.getLocale()));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info(messageSource.getMessage("afterPropertiesSet",new Object[] {"PaymentService"}, "property afterPropertiesSet not exist", config.getLocale()));
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        log.info(messageSource.getMessage("setApplicationContext",new Object[] {"PaymentService"}, "property setApplicationContext not exist", config.getLocale()));
    }

    public void myPostConstruct() {
        log.info(messageSource.getMessage("myPostConstruct",new Object[] {"PaymentService"}, "property myPostConstruct not exist", config.getLocale()));
    }

    public void myPreDestory() {
        log.info(messageSource.getMessage("myPreDestory",new Object[] {"PaymentService"}, "property myPreDestory not exist", config.getLocale()));
    }

    @Override
    public String toString() {
        return "PaymentService{" +
                "adaptor=" + alipayAdaptor +
                '}';
    }
}

