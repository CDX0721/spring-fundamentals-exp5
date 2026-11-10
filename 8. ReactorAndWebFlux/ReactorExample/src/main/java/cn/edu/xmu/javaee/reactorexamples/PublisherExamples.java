package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Flux;

/**
 * 最基础的 Flux 示例。
 *
 * <p>本示例重点说明：</p>
 * <ul>
 *     <li>Flux 是 Publisher 的具体实现，可以发布 0..N 个元素；</li>
 *     <li>创建 Flux 时并不会真正执行数据流；</li>
 *     <li>只有 Subscriber 订阅之后，数据流才开始运行；</li>
 *     <li>Flux.range(...) 创建的是冷流，每次订阅都会重新执行。</li>
 * </ul>
 */
public class PublisherExamples {

    public static void main(String[] args) {
        /*
         * Flux.range(1, 4) 只是创建一个 Publisher。
         *
         * doOnSubscribe / doOnNext / doOnComplete 都是“生命周期观察操作符”，
         * 用于观察订阅开始、元素到达和正常完成三个时刻。
         */
        Flux<Integer> numbers = Flux.range(1, 4)
                // 当有 Subscriber 真正订阅时触发
                .doOnSubscribe(signal -> System.out.println("subscribed"))
                // 每发送一个元素时触发，相当于观察 onNext 信号
                .doOnNext(value -> System.out.println("emit: " + value))
                // 数据流正常结束时触发，相当于观察 onComplete 信号
                .doOnComplete(() -> System.out.println("completed"));

        /*
         * 这里只是创建了 Flux，还没有订阅者。
         * 因此控制台不会看到 emit/completed 输出。
         */
        System.out.println("创建数据流，但还没有订阅");

        /*
         * subscribe() 是 Subscriber 侧的动作。
         * 这里使用无参数订阅，表示只启动数据流，不显式处理 onNext/onError/onComplete。
         *
         * 订阅发生后，Flux 才开始向订阅者发送 1、2、3、4。
         */
        numbers.subscribe(value -> System.out.println("第一个订阅者: " + value));
        System.out.println("第一次订阅结束");

        /*
         * Flux.range 是冷流。
         * 每次重新订阅，都会重新执行一次完整的数据发布过程。
         * 因此第二次订阅仍会再次输出 1 到 4。
         */
        System.out.println("再次订阅：冷流会重新执行");
        numbers.subscribe(value -> System.out.println("第二个订阅者: " + value));
    }
}