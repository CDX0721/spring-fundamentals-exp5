package cn.edu.xmu.javaee.chapter1.dependencyinjection.bean;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(value = "singleton")
public class WePayAdaptor implements PayAdaptor{
    public WePayAdaptor() {
    }

    @Override
    public String toString() {
        return "WePayAdaptor{}";
    }
}
