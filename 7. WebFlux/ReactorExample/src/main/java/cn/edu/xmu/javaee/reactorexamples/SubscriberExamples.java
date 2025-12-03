package cn.edu.xmu.javaee.reactorexamples;

import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;

public class SubscriberExamples {



    public static void main(String[] args){
        Flux<Integer> ints = Flux.range(1, 4);
        BaseSubscriber<Integer> subscriber = new BaseSubscriber<Integer>() {
            @Override
            protected void hookOnNext(Integer value) {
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
