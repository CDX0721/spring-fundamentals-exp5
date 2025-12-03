package cn.edu.xmu.javaee.reactorexamples;

import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;

public class SubscriberExamples {



    public static void main(String[] args){
        Flux<String> ints = Flux.just("袜子", "裤子", "帽子", "手套", "裙子");

        BaseSubscriber<String> subscriber = new BaseSubscriber<String>() {
            @Override
            protected void hookOnNext(String value) {
                System.out.println(value);
                request(1);
            }

            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                System.out.println("subscribed");
                request(1);
            }
        };

        ints.subscribe(subscriber);
    }
}
