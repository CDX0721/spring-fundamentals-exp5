package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mono 示例。
 *
 * <p>Mono 是 Publisher 的一种实现，表示 0 或 1 个元素，
 * 适合单个查询结果、单个命令结果、空结果或单个错误结果。</p>
 *
 * <p>本示例还演示了 Reactor 的惰性执行特性：
 * 没有订阅时，数据流不会执行；同一个 cold Mono 被订阅两次时，
 * 每次订阅都会重新执行数据源。</p>
 */
public class MonoExamples {

    public static void main(String[] args) {
        /*
         * Mono.fromCallable 接收一个 Callable。
         * 注意：这里只是把 Callable 包装成 Publisher，
         * 还没有真正执行 Callable 中的代码。
         */
        Mono<String> lazy = Mono.fromCallable(() -> {
            System.out.println("执行 fromCallable");
            return "result";
        });

        System.out.println("尚未订阅");

        /*
         * 第一次订阅开始执行 fromCallable。
         */
        lazy.subscribe(value -> System.out.println("第一个订阅者: " + value));

        /*
         * 第二次订阅会再次执行 fromCallable。
         * 这说明 Mono.fromCallable 创建的是冷流，每次订阅都有独立的执行过程。
         */
        lazy.subscribe(value -> System.out.println("第二个订阅者: " + value));

        /*
         * defaultIfEmpty：如果 Mono 没有任何元素，就提供一个默认元素。
         * 这里 Mono.empty() 表示没有元素，因此输出 default-value。
         */
        /*Mono.<String>empty()
                .defaultIfEmpty("default-value")
                .subscribe(value -> System.out.println("defaultIfEmpty: " + value));
*/
        /*
         * switchIfEmpty：如果当前 Mono 为空，则切换到另一个 Publisher。
         * 与 defaultIfEmpty 不同，switchIfEmpty 可以切换到一个可能异步执行的数据源。
         */
/*        Mono.<String>empty()
                .switchIfEmpty(Mono.just("fallback-value"))
                .subscribe(value -> System.out.println("switchIfEmpty: " + value));*/

        /*
         * Mono.defer 会等到订阅时才创建 Mono。
         * 因此每次订阅都会重新执行 defer 中的 Supplier，
         * 这里通过 AtomicInteger 可以看到不同的序号。
         */
        AtomicInteger sequence = new AtomicInteger();
        Mono<String> deferred = Mono.defer(() ->
                Mono.just("request-" + sequence.incrementAndGet()));

        deferred.subscribe(value -> System.out.println("defer 第一次: " + value));
        deferred.subscribe(value -> System.out.println("defer 第二次: " + value));
    }
}