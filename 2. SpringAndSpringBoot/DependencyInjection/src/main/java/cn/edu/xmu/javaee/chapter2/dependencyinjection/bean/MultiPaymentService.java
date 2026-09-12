package cn.edu.xmu.javaee.chapter2.dependencyinjection.bean;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class MultiPaymentService {
    private final PayAdaptor[] payAdaptors;

    @Override
    public String toString() {
        StringBuffer adaptors = new StringBuffer();
        for (PayAdaptor adaptor : payAdaptors){
            adaptors.append(adaptor.toString());
        }
        return "MultiPaymentService{" +
                "adaptor=" +  adaptors.toString()+
                '}';
    }
}
