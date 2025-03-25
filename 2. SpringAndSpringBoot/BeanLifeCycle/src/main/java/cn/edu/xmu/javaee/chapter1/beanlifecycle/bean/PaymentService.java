package cn.edu.xmu.javaee.chapter1.beanlifecycle.bean;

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

    private Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final MessageSource messageSource;

    private final PayAdaptor alipayAdaptor;

    public PaymentService(PayAdaptor alipayAdaptor, MessageSource messageSource)
    {
        this.messageSource = messageSource;
        this.alipayAdaptor = alipayAdaptor;
        log.info(messageSource.getMessage("constructor", new Object[] {"PaymentService"}, "property constructor not exist", Locale.ENGLISH));
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        log.info("AliPayAdaptor.setBeanFactory invoke");
    }

    @Override
    public void setBeanName(String name) {
        log.info("Boss.setBeanName invoke");
    }

    @Override
    public void destroy() throws Exception {
        log.info("AliPayAdaptor.destory invoke");
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("AliPayAdaptor.afterPropertiesSet invoke");
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        log.info("AliPayAdaptor.setApplicationContext invoke");
    }

    public String getBossName() {
        return bossName;
    }

    @Value("${AliPayAdaptor.bossName}")
    public void setBossName(String bossName) {
        this.bossName = bossName;
        log.info("Boss.setBossName invoke: Boss name="+bossName);
    }

    public void myPostConstruct() {
        log.info("Boss.myPostConstruct invoke");
    }

    public void myPreDestory() {
        log.info("Boss.myPreDestory invoke");
    }
}

