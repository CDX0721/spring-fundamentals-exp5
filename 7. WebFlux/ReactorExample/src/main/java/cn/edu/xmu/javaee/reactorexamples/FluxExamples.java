package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Flux;

public class FluxExamples {

    public static void main(String[] args){
        Flux<String> ints = Flux.range(1, 4)
                .map(i -> {
                    if (i <= 3){
                        return String.format("Hello_%d", i);
                    }
                    throw new RuntimeException("Got to 4");
                });

        ints.subscribe(i -> System.out.println(i),
                exception -> System.out.println(exception));
/*
        ints.subscribe(i -> System.out.println(i),
                exception -> System.out.println(exception),
                () -> System.out.println("Done"));
*/
    }
}
