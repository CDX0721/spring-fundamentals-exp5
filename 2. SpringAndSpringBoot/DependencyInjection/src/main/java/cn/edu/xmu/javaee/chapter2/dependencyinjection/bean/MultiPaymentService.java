package cn.edu.xmu.javaee.chapter2.dependencyinjection.bean;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Arrays;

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
