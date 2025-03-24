package cn.edu.xmu.javaee.chapter1.dependencyinjection;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(value = "singleton")
public class AliPayAdaptor implements PayAdaptor{
    public AliPayAdaptor() {
    }

    @Override
    public String toString() {
        return "AliPayAdaptor{}";
    }
}
