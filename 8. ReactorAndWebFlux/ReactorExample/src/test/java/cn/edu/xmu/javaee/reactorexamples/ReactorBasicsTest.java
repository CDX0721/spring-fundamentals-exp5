package cn.edu.xmu.javaee.reactorexamples;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/**
 * Reactor 基础操作符测试。
 *
 * <p>StepVerifier 不只是验证最终结果，而是按顺序验证响应式信号：
 * onNext、onError、onComplete 以及请求数量。</p>
 */
class ReactorBasicsTest {

    /**
     * 验证 map/filter/take 的操作顺序。
     */
    @Test
    void mapFilterAndTakeProduceExpectedSignals() {
        Flux<Integer> result = Flux.range(1, 6)
                // 先过滤奇数，只保留 2、4、6
                .filter(value -> value % 2 == 0)
                // 再同步转换为原值的 10 倍
                .map(value -> value * 10)
                // 只取前两个元素，剩余元素会被取消
                .take(2);

        StepVerifier.create(result)
                // 2*10=20，4*10=40
                .expectNext(20, 40)
                // take(2) 取满两个元素后正常完成
                .verifyComplete();
    }

    /**
     * 验证 concatMap 保持源顺序。
     */
    @Test
    void concatMapPreservesOrder() {
        StepVerifier.create(Flux.just("A", "B", "C")
                        // concatMap 等待前一个内部 Publisher 完成后才处理下一个元素
                        .concatMap(value -> Mono.just(value.toLowerCase())))
                .expectNext("a", "b", "c")
                .verifyComplete();
    }

    /**
     * 验证 Mono 为空时可以切换到备用 Publisher。
     */
    @Test
    void emptyMonoCanSwitchToFallback() {
        StepVerifier.create(
                        Mono.<String>empty()
                                // 当前 Mono 没有元素时，切换到 fallback
                                .switchIfEmpty(Mono.just("fallback")))
                .expectNext("fallback")
                .verifyComplete();
    }

    /**
     * 验证 zip 会把多个 Publisher 的对应元素组合成 Tuple。
     */
    @Test
    void zipCombinesTwoResults() {
        StepVerifier.create(Mono.zip(Mono.just("product"), Mono.just(99L)))
                .assertNext(tuple -> {
                    org.junit.jupiter.api.Assertions.assertEquals("product", tuple.getT1());
                    org.junit.jupiter.api.Assertions.assertEquals(99L, tuple.getT2());
                })
                .verifyComplete();
    }
}