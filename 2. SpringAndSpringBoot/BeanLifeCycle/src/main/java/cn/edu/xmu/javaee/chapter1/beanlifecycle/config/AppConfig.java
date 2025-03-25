// JavaEEPlatform by School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.chapter1.beanlifecycle.config;

import cn.edu.xmu.javaee.chapter1.beanlifecycle.bean.PayAdaptor;
import cn.edu.xmu.javaee.chapter1.beanlifecycle.bean.PaymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@Configuration
public class AppConfig {

    @Bean(initMethod = "myPostConstruct", destroyMethod = "myPreDestory")
    public PaymentService paymentService(PayAdaptor aliPayAdaptor) {
        return new PaymentService(aliPayAdaptor, messageSource());
    }

    @Bean
    public ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }
}
