package cn.edu.xmu.javaee.reactorexamples;

import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;

/**
 * 背压与取消订阅示例。
 *
 * <p>Reactive Streams 规定：Subscriber 通过 Subscription.request(n)
 * 告诉 Publisher 自己当前可以接收多少个元素。</p>
 *
 * <p>背压不是“性能优化”，而是发布者和订阅者之间的协议：
 * Publisher 不能在 Subscriber 没有请求时无限推送数据。</p>
 */
public class BackpressureExamples {

    public static void main(String[] args) {
      //  manualRequest();
        limitRate();
       cancellation();
    }

    /**
     * 手动 request(n) 示例。
     */
    private static void manualRequest() {
        System.out.println("手动 request(2)");

        /*
         * BaseSubscriber 是 Subscriber 的基类。
         * subscribe() 后，Publisher 会先调用 hookOnSubscribe，
         * 把 Subscription 控制对象交给当前 Subscriber。
         */
        Flux.range(1, 6).subscribe(new BaseSubscriber<>() {

            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                /*
                 * 初始声明需求为 2。
                 * 在 request(2) 之前，Publisher 不应该发送任何元素。
                 */
                request(2);
            }

            @Override
            protected void hookOnNext(Integer value) {
                System.out.println("  received: " + value);
                /*
                 * 每处理完一个元素，再请求一个。
                 * 这样可以精确控制上游发送速度。
                 */
                request(1);
            }
        });
    }

    /**
     * limitRate 示例。
     */
    private static void limitRate() {
        System.out.println("limitRate(2)");

        /*
         * limitRate(2) 设置的是上游预取策略。
         * Subscriber 仍然会自动请求数据，但 Reactor 会把批量请求控制在较小范围内，
         * 避免上游一次预取过多元素。
         */
        Flux.range(1, 6)
                .limitRate(1)
                .subscribe(value -> System.out.println("  received: " + value));
    }

    /**
     * 取消订阅示例。
     */
    private static void cancellation() {
        System.out.println("取消订阅");

        Flux.range(1, 100).subscribe(new BaseSubscriber<>() {
            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                // 初始只请求 1 个元素
                request(1);
            }

            @Override
            protected void hookOnNext(Integer value) {
                System.out.println("  received: " + value);
                /*
                 * cancel() 会通知上游停止发送数据并释放相关资源。
                 * 取消后不会再有 onNext、onError 或 onComplete。
                 */
                if (2==value) {
                    System.out.println("  received before cancel: " + value);
                    cancel();
                }
                request(1);
            }
        });
    }
}