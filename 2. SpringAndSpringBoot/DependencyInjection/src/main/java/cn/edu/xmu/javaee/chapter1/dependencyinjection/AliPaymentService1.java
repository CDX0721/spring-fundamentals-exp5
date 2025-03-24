package cn.edu.xmu.javaee.chapter1.dependencyinjection;

import org.springframework.stereotype.Component;

@Component
public class AliPaymentService1 {
    private AliPayAdaptor payAdaptor;

    public AliPaymentService1(AliPayAdaptor payAdaptor) {
        this.payAdaptor = payAdaptor;
    }

    @Override
    public String toString() {
        return "PaymentService{" +
                "adaptor=" + payAdaptor +
                '}';
    }
}
