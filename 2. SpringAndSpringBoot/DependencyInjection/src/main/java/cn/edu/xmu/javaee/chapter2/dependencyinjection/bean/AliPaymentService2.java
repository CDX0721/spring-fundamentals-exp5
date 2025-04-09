package cn.edu.xmu.javaee.chapter2.dependencyinjection.bean;

import org.springframework.stereotype.Component;

@Component
public class AliPaymentService2 {
    private final PayAdaptor aliPayAdaptor;

    public AliPaymentService2(PayAdaptor aliPayAdaptor) {

        this.aliPayAdaptor = aliPayAdaptor;
    }

    @Override
    public String toString() {
        return "PaymentService{" +
                "adaptor=" + aliPayAdaptor +
                '}';
    }
}
