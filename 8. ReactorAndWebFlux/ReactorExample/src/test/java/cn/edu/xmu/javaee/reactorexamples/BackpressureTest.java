package cn.edu.xmu.javaee.reactorexamples;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

/**
 * 背压测试。
 *
 * <p>StepVerifier.create(publisher, 0) 可以创建初始需求为 0 的订阅，
 * 然后通过 thenRequest(n) 精确控制每次向上游请求的元素数量。</p>
 */
class BackpressureTest {

    /**
     * Subscriber 请求多少，Publisher 才发送多少。
     */
    @Test
    void subscriberControlsDemand() {
        StepVerifier.create(Flux.range(1, 5), 0)
                // 先请求 2 个，Element 1、2 才会到达
                .thenRequest(2)
                .expectNext(1, 2)
                // 再请求 2 个
                .thenRequest(2)
                .expectNext(3, 4)
                // 最后请求 1 个
                .thenRequest(1)
                .expectNext(5)
                .verifyComplete();
    }

    /**
     * 取消订阅后，上游不再发送后续元素。
     */
    @Test
    void cancellationStopsFurtherSignals() {
        StepVerifier.create(Flux.range(1, 100))
                .expectNext(1, 2)
                // 取消后不会继续验证 3..100
                .thenCancel()
                .verify();
    }

    /**
     * limitRate 限制预取批量，但不会丢失元素。
     */
    @Test
    void limitRateStillDeliversAllValues() {
        StepVerifier.create(Flux.range(1, 6).limitRate(2))
                .expectNext(1, 2, 3, 4, 5, 6)
                .verifyComplete();
    }
}