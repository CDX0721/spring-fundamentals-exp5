package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Flux;

public class SimpleExamples {

    public static void main(String[] args){
        Flux<Integer> ints = Flux.range(1, 4);
        ints.subscribe(i -> System.out.println(i));
    }
}
