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

            @Override
            protected void hookOnError(Throwable throwable){
                System.out.println("error = "+ throwable);
            }

            @Override
            protected void hookOnComplete(){
                System.out.println("completed");
            }
        };

        Flux<String> flux = ints.log().map(value -> {
            if ("帽子".equals(value)){
                int i = 1 / 0;
            }
            return value + 1;
        }).log();

        flux.subscribe(subscriber);
        System.out.println("===================");
        flux.subscribe(value -> System.out.println("第二个订阅者 = "+value));
    }
}
