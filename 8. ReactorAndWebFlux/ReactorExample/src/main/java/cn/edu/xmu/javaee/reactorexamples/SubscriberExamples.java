package cn.edu.xmu.javaee.reactorexamples;

import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.Flux;

/**
 * 自定义 Subscriber 与手动背压示例。
 *
 * <p>Reactive Streams 的核心关系是：</p>
 * <pre>
 * Subscriber  --subscribe()-->  Publisher
 * Subscriber  --request(n)-->   Subscription
 * Publisher   --onNext()-->     Subscriber
 * </pre>
 *
 * <p>BaseSubscriber 是 Reactor 提供的 Subscriber 基类。
 * 通过重写 hookOnSubscribe / hookOnNext / hookOnError / hookOnComplete，
 * 可以清楚看到订阅、请求、数据接收和终止信号的先后顺序。</p>
 */
public class SubscriberExamples {

    public static void main(String[] args) {
        /*
         * Flux.just 创建一个发布 5 个字符串的 Publisher。
         * 此时数据还没有发送，只有订阅者订阅后才开始发送。
         */
        Flux<String> products = Flux.just("雨伞", "裤子", "帽子", "手套", "裙子");

        /*
         * 创建一个自定义 Subscriber。
         * 这里重点演示 request(n)：订阅者主动告诉 Publisher 自己当前能接收多少个元素。
         */
        BaseSubscriber<String> subscriber = new BaseSubscriber<>() {

            /**
             * 订阅成功时调用。
             *
             * @param subscription Publisher 与当前 Subscriber 之间的订阅控制对象
             */
            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                System.out.println("subscribed");
                /*
                 * 初始只请求 2 个元素。
                 * Publisher 在没有收到 request 之前，不应该向 Subscriber 推送数据。
                 */
                request(2);
            }

            /**
             * 每收到一个元素时调用。
             */
            @Override
            protected void hookOnNext(String value) {
                System.out.println("onNext: " + value);
                /*
                 * 每消费完一个元素，再请求 1 个。
                 * 这样形成“消费一个、请求一个”的背压节奏。
                 */
                request(3);
            }

            /**
             * 上游发送 onError 时调用。
             * onError 是终止信号，之后不会再有 onNext 或 onComplete。
             */
            @Override
            protected void hookOnError(Throwable throwable) {
                System.out.println("onError: " + throwable.getMessage());
            }

            /**
             * 上游发送 onComplete 时调用。
             * onComplete 是正常终止信号，之后不会再有 onNext 或 onError。
             */
            @Override
            protected void hookOnComplete() {
                System.out.println("completed");
            }
        };

        /*
         * Subscriber 订阅 Publisher。
         * 订阅建立后，Reactive Streams 会先把 Subscription 通过 onSubscribe 交给 Subscriber。
         */
        products.subscribe(subscriber);

        System.out.println("===================");

        /*
         * ==================== 第二个订阅者：Lambda 形式 ====================
         *
         * 这一行：
         *
         *     products.subscribe(value -> System.out.println("第二个订阅者: " + value));
         *
         * 中的 Lambda：
         *
         *     value -> System.out.println("第二个订阅者: " + value)
         *
         * 本身只是 onNext 回调，它不是一个手写的 Subscriber 对象。
         *
         * subscribe(Consumer) 是 Reactor 提供的一个便捷重载方法。
         * 当我们传入这个 Lambda 时，Reactor 会在内部创建一个 Subscriber
         * （可以理解为 LambdaSubscriber），再由这个内部 Subscriber 完成真正的订阅。
         *
         * 内部执行过程可以近似理解为：
         *
         *     1. Publisher 调用内部 Subscriber.onSubscribe(subscription)；
         *     2. 内部 Subscriber 向上游请求数据；
         *     3. 每收到一个元素，就调用一次我们传入的 Lambda；
         *     4. 数据发送完成后，内部 Subscriber 收到 onComplete；
         *     5. 如果发生异常，则收到 onError。
         *
         * 因此这里的关系是：
         *
         *     Publisher（Flux.just）
         *          ↓ subscribe()
         *     内部 LambdaSubscriber（Reactor 自动创建）
         *          ↓ 每个 onNext 调用一次
         *     value -> System.out.println(...)（我们传入的回调）
         *
         * 这个 subscribe(Consumer) 重载只显式处理 onNext。
         * 它没有显式传入 onError 和 onComplete，因此这两个终止信号
         * 会使用 Reactor 的默认处理逻辑。
         *
         * 另外，这个便捷重载会自动向上游请求数据，默认不提供像
         * BaseSubscriber 那样的手动 request(n) 精细控制。
         * 如果需要观察或控制背压，应该像上面的 BaseSubscriber 示例一样，
         * 在 hookOnSubscribe / hookOnNext 中调用 request(n)。
         *
         * subscribe(Consumer) 的返回值是一个 Disposable。
         * 调用方可以保存它，并在需要时调用 disposable.dispose() 取消订阅。
         * 本示例只关注数据回调，因此没有保存这个返回值。
         *
         * Flux.just 创建的是冷流，所以这个 Lambda 订阅者会独立地
         * 再次接收到完整数据："雨伞"、"裤子"、"帽子"、"手套"、"裙子"。
         *
         */
        products.subscribe(value -> System.out.println("第二个订阅者: " + value));
    }
}