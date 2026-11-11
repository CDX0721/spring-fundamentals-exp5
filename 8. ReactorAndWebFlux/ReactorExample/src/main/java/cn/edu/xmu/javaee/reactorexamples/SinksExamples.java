package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Sinks;

/**
 * Sink 示例。
 *
 * <p>Sink 是 Reactor 提供的“发布端 API”，用于把外部事件手动送入响应式流。
 * Processor 在新版 Reactor 中已不是首选，需要热流、多播或重放时通常使用 Sinks。</p>
 *
 * <p>关键关系：</p>
 * <pre>
 * 业务代码 --tryEmitNext--> Sink --asFlux()--> Flux/Publisher --subscribe()--> Subscriber
 * </pre>
 *
 * <p>Sink 不是 Subscriber，也不订阅上游；它负责的是发布侧。
 * 通过 asFlux()/asMono() 才能得到 Subscriber 可以订阅的 Publisher。</p>
 */
public class SinksExamples {

    public static void main(String[] args) {
        multicast();
        //replay();
        //one();
    }

    /**
     * multicast：多个订阅者共享同一个 Sink 发布的实时事件。
     */
    private static void multicast() {
        /*
         * multicast() 表示支持多个订阅者。
         * onBackpressureBuffer() 表示在订阅者暂时消费不过来时进行缓冲。
         */
        Sinks.Many<String> sink = Sinks.many().multicast().onBackpressureBuffer();

        /*
         * Sink 本身不是 Publisher。
         * asFlux() 会把 Sink 暴露成 Flux，Subscriber 才能订阅。
         */
        sink.asFlux().doOnNext(value -> System.out.println("emit: " + value))
                // 数据流正常结束时触发，相当于观察 onComplete 信号
                .doOnComplete(() -> System.out.println("completed"))
                .subscribe(value -> System.out.println("subscriber-1: " + value));
        sink.asFlux().doOnNext(value -> System.out.println("emit: " + value))
                // 数据流正常结束时触发，相当于观察 onComplete 信号
                .doOnComplete(() -> System.out.println("completed"))
                .subscribe(value -> System.out.println("subscriber-2: " + value));

        /*
         * tryEmitNext 对应 Reactive Streams 的 onNext。
         * 两个订阅者都会收到同一个事件。
         */
        sink.tryEmitNext("event-1");
        //热流
        sink.asFlux().doOnNext(value -> System.out.println("emit: " + value))
                // 数据流正常结束时触发，相当于观察 onComplete 信号
                .doOnComplete(() -> System.out.println("completed"))
                .subscribe(value -> System.out.println("subscriber-3: " + value));
        sink.tryEmitNext("event-2");

        // tryEmitComplete 对应 onComplete，通知订阅者数据流正常结束
        sink.tryEmitComplete();
    }

    /**
     * replay：缓存历史事件，后订阅者也能收到之前发布的数据。
     */
    private static void replay() {
        Sinks.Many<Integer> sink = Sinks.many().replay().all();

        /*
         * 先发布数据，此时还没有订阅者。
         * replay().all() 会把这些历史数据缓存起来。
         */
        sink.tryEmitNext(1);
        sink.tryEmitNext(2);

        /*
         * 后订阅者可以从 Sink 中重放已经缓存的 1 和 2。
         */
        sink.asFlux().take(2)
                .subscribe(value -> System.out.println("late subscriber: " + value));
    }

    /**
     * Sinks.One：表示 0 或 1 个结果，可通过 asMono() 暴露为 Mono。
     */
    private static void one() {
        Sinks.One<String> sink = Sinks.one();

        /*
         * asMono() 把 Sink 转换成 Mono<Publisher>。
         * Subscriber 订阅这个 Mono 后，等待 Sink 发出单个值。
         */
        sink.asMono().subscribe(value -> System.out.println("Sinks.One: " + value));

        /*
         * tryEmitValue 发出一个 onNext 值，并自动发出 onComplete。
         */
        sink.tryEmitValue("single-result");
    }
}