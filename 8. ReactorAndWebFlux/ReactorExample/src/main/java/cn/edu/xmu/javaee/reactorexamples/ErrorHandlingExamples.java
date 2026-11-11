package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 错误处理、超时与重试示例。
 *
 * <p>在响应式流中，错误是 onError 终止信号。
 * 一旦发生 onError，后续不会再出现 onNext 或 onComplete。</p>
 *
 * <p>Reactor 提供 onErrorReturn、onErrorResume、onErrorMap、timeout、
 * retryWhen 等操作符，用于在数据流层面处理错误。</p>
 */
public class ErrorHandlingExamples {

    public static void main(String[] args) {
        /*
         * map 中的 Integer.parseInt 抛出 NumberFormatException，
         * onErrorReturn 会把任何异常替换成一个静态默认值。
         */
        Flux.just("1","bad-value","2")
                .map(value -> Integer.parseInt(value))
                .onErrorReturn(-1)
                .subscribe(value -> System.out.println("onErrorReturn: " + value));

        /*
         * onErrorResume 可以根据异常类型动态选择一个备用 Publisher。
         * 与 onErrorReturn 相比，备用逻辑可以是异步的。
         */
        Flux.just("1","bad-value","2")
                .map(value -> Integer.parseInt(value))
                .onErrorResume(error -> Flux.just(2,3,4))
                .subscribe(value -> System.out.println("onErrorResume: " + value));

        /*
         * retryWhen 在发生错误时根据 Retry 策略重新订阅上游。
         *
         * Mono.defer 很重要：它保证每次重试时都重新执行内部逻辑。
         * 如果直接用 Mono.just/error 构造，重试时可能不会重新执行期望的业务代码。
         */
        AtomicInteger attempts = new AtomicInteger();
        String value = Mono.defer(() -> {
                    int current = attempts.incrementAndGet();
                    System.out.println("尝试次数: " + current);
                    return current < 3
                            ? Mono.error(new IllegalStateException("temporary error"))
                            : Mono.just("success");
                })
                // 最多重试 2 次，每次间隔 50ms
                .retryWhen(Retry.fixedDelay(2, Duration.ofMillis(50)))
                .block();

        System.out.println("retry result: " + value);
    }
}