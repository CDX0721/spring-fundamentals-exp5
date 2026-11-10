package cn.edu.xmu.javaee.reactorexamples;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Scheduler 与 Sink 测试。
 */
class SchedulerAndSinksTest {

    /**
     * subscribeOn 会把上游执行切换到指定调度器线程。
     */
    @Test
    void boundedElasticRunsWorkOnAnotherThread() {
        String testThread = Thread.currentThread().getName();

        StepVerifier.create(
                        Mono.fromCallable(() -> Thread.currentThread().getName())
                                // 将订阅和上游执行切换到 boundedElastic 线程池
                                .subscribeOn(Schedulers.boundedElastic()))
                // 验证实际执行线程不是测试主线程
                .assertNext(workerThread -> assertNotEquals(testThread, workerThread))
                .verifyComplete();
    }

    /**
     * replay Sink 会缓存已经发布的数据，后订阅者也能收到。
     */
    @Test
    void replaySinkDeliversEarlierValuesToLateSubscriber() {
        /*
         * replay().all() 会缓存所有历史事件。
         */
        Sinks.Many<Integer> sink = Sinks.many().replay().all();

        /*
         * 先发布 1 和 2，此时还没有订阅者。
         */
        sink.tryEmitNext(1);
        sink.tryEmitNext(2);

        /*
         * 后订阅者订阅 asFlux() 后，可以重放之前的 1、2。
         * take(2) 收到两个元素后完成。
         */
        StepVerifier.create(sink.asFlux().take(2))
                .expectNext(1, 2)
                .verifyComplete();
    }
}