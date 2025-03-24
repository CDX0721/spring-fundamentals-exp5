package cn.edu.xmu.javaee.chapter1.dependencyinjection;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class PaymentService {
    private PayAdaptor payAdaptor;

    public PaymentService(@Qualifier("wePayAdaptor") PayAdaptor payAdaptor) {
        this.payAdaptor = payAdaptor;
    }

    @Override
    public String toString() {
        return "PaymentService{" +
                "adaptor=" + payAdaptor +
                '}';
    }
}
