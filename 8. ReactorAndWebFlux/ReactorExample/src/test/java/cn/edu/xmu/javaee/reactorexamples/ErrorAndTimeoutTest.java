package cn.edu.xmu.javaee.reactorexamples;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 错误处理、超时与重试测试。
 *
 * <p>StepVerifier 可以验证错误信号，也可以通过虚拟时间快速验证 timeout，
 * 不需要在测试中真正等待数秒。</p>
 */
class ErrorAndTimeoutTest {

    /**
     * onErrorResume 可以把错误转换成备用数据。
     */
    @Test
    void onErrorResumeProvidesFallback() {
        StepVerifier.create(
                        Mono.<Integer>error(new IllegalStateException("down"))
                                .onErrorResume(error -> Mono.just(0)))
                .expectNext(0)
                .verifyComplete();
    }

    /**
     * 使用虚拟时间验证 timeout 会产生 TimeoutException。
     */
    @Test
    void timeoutIsObservedWithVirtualTime() {
        StepVerifier.withVirtualTime(
                        () -> Mono.never().timeout(Duration.ofSeconds(2)))
                // 虚拟时间向前推进 3 秒，触发 2 秒超时
                .thenAwait(Duration.ofSeconds(3))
                .expectError(TimeoutException.class)
                .verify();
    }

    /**
     * 验证 retryWhen 可以在临时错误后重新订阅上游。
     */
    @Test
    void retryCanRecoverFromTemporaryError() {
        AtomicInteger attempts = new AtomicInteger();

        /*
         * Mono.defer 确保每次重试时重新执行 Supplier，
         * 因此 attempts 能正确记录每次订阅尝试。
         */
        Mono<String> result = Mono.defer(() -> attempts.incrementAndGet() < 3
                        ? Mono.error(new IllegalStateException("temporary"))
                        : Mono.just("success"))
                // 最多重试 2 次，每次间隔 10ms
                .retryWhen(Retry.fixedDelay(2, Duration.ofMillis(10)));

        StepVerifier.create(result)
                .expectNext("success")
                .verifyComplete();
    }
}