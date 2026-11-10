package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Flux;

/**
 * Flux 的信号与 map 操作符示例。
 *
 * <p>Reactive Streams 中，Subscriber 可能收到三类信号：</p>
 * <ol>
 *     <li>onNext：0..N 个数据元素；</li>
 *     <li>onComplete：正常完成信号；</li>
 *     <li>onError：异常终止信号。</li>
 * </ol>
 *
 * <p>map 是同步的一对一转换操作符。它不会改变元素个数，
 * 只会在每个元素经过时执行一次转换函数。</p>
 */
public class FluxExamples {

    public static void main(String[] args) {
        /*
         * 这里定义了一个 Flux 数据处理链：
         * 1. Flux.range 发布 1 到 4；
         * 2. map 对每个元素做同步转换；
         * 3. log 输出 Reactor 内部的 onSubscribe/onNext/onError 等信号，便于观察生命周期。
         */
        Flux<String> messages = Flux.range(1, 4)
                .map(number -> {
                    /*
                     * map 是同步操作符：
                     * 上游每到达一个元素，就立即计算并返回一个新元素。
                     */
                    if (number == 4) {
                        /*
                         * 操作符内部抛出异常时，Reactor 会把异常转换成 onError 终止信号，
                         * 后续元素不会再继续处理。
                         */
                        throw new IllegalStateException("不能处理第 4 个元素");
                    }
                    return "Hello_" + number;
                })
                // log() 是调试操作符，不是业务转换逻辑
                .log();

        /*
         * subscribe 的三个参数分别对应：
         * 1. onNext 消费者；
         * 2. onError 处理器；
         * 3. onComplete 处理器。
         *
         * 这里没有手动 request(n)，因为 subscribe(Consumer...) 内部会使用
         * LambdaSubscriber 自动向上游请求数据。
         */
        messages.subscribe(
                value -> System.out.println("onNext: " + value),
                error -> System.out.println("onError: " + error.getMessage()),
                () -> System.out.println("onComplete")
        );
    }
}