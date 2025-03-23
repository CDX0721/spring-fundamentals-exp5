package cn.edu.xmu.javaee.chapter1.beandefinition;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PaymentService {
    private AliPayAdaptor aliPayAdaptor;

    @Autowired
    public PaymentService(AliPayAdaptor aliPayAdaptor) {
        this.aliPayAdaptor = aliPayAdaptor;
    }

    @Override
    public String toString() {
        return "PaymentService{" +
                "adaptor=" + aliPayAdaptor +
                '}';
    }
}
