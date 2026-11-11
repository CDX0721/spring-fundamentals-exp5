package cn.edu.xmu.javaee.reactorexamples;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Reactor 常用操作符示例。
 *
 * <p>操作符不是普通集合方法，而是响应式流中的处理阶段：</p>
 * <ul>
 *     <li>map：同步一对一转换；</li>
 *     <li>flatMap：异步展开，可能交错到达；</li>
 *     <li>concatMap：异步展开，但保持源数据顺序；</li>
 *     <li>filter / take：过滤和限制数量；</li>
 *     <li>zip：组合多个结果；</li>
 *     <li>merge：按实际到达时间合并多个流；</li>
 *     <li>switchIfEmpty：空流时切换到另一个 Publisher。</li>
 * </ul>
 *
 * <p>注意：main 方法中的 blockLast() 仅用于让控制台示例等待异步流结束。
 * 在 WebFlux 请求链路中不要调用 block/blockLast，订阅工作由 WebFlux 完成。</p>
 */
public class OperatorExamples {

    public static void main(String[] args) {
        Flux<Integer> numbers = Flux.range(1, 6);

        /*
         * map 是同步的一对一转换。
         * 上游每个元素到达时立即执行转换函数，元素数量和顺序保持不变。
         */
        System.out.println("map: 同步一对一转换");
        numbers.map(number -> number * 10)
                .subscribe(value -> System.out.println("  " + value));

        /*
         * filter 过滤不满足条件的元素；
         * take(2) 只保留前两个满足条件的元素，然后主动取消上游。
         */
        System.out.println("filter/take: 过滤并限制数量");
        numbers.filter(number -> number % 2 == 0)
                .take(2)
                .subscribe(value -> System.out.println("  " + value));

        /*
         * flatMap 会把每个元素映射成一个 Publisher，再把这些 Publisher 合并。
         *
         * 由于 delayElement 是异步操作，不同内部流可能交错完成，
         * 因此 flatMap 通常不保证最终顺序。
         */
        System.out.println("flatMap: 异步转换，交错到达");
        Flux.just("A", "B", "C")
                .flatMap(name -> Mono.just(name + "-done")
                        .delayElement(Duration.ofMillis(switch (name) {
                            case "A" -> 120;
                            case "B" -> 30;
                            default -> 80;
                        })))
                .doOnNext(value -> System.out.println("  " + value))
                // 仅用于 main 示例等待异步流结束
                .blockLast();

        /*
         * concatMap 同样把元素映射成 Publisher，
         * 但它会等待前一个内部 Publisher 完成后再订阅下一个，因此保持源顺序。
         */
      System.out.println("concatMap: 保持源顺序");
        Flux.just("A", "B", "C")
                .concatMap(name -> Mono.just(name + "-done")
                        .delayElement(Duration.ofMillis(switch (name) {
                            case "A" -> 120;
                            case "B" -> 30;
                            default -> 80;
                        })))
                .doOnNext(value -> System.out.println("  " + value))
                .blockLast();

        /*
         * zip 会等待多个 Publisher 都产生对应位置的元素，
         * 然后把它们组合成一个 Tuple。
         */

        System.out.println("zip: 组合两个结果");
        Flux.zip(Flux.just("product-1", "product-2", "product-3"), Flux.just(99L, 100L, 101L))
                .subscribe(tuple -> System.out.println("  " + tuple.getT1() + "=" + tuple.getT2()));


        /*
         * merge 不等待各数据源按相同顺序对齐，
         * 哪个数据源先产生元素，就先把哪个元素向下游发送。
         */
        System.out.println("merge: 按实际到达时间合并");
        Flux.merge(
                        Mono.just("slow").delayElement(Duration.ofMillis(120)),
                        Mono.just("fast").delayElement(Duration.ofMillis(30)))
                .doOnNext(value -> System.out.println("  " + value))
                .blockLast();

        /*
         * switchIfEmpty 只在原 Publisher 没有产生任何元素时，
         * 才切换到一个备用 Publisher。
         */
        System.out.println("switchIfEmpty: 空结果时切换数据源");
        Mono.<String>empty()
                .switchIfEmpty(Mono.just("fallback"))
                .subscribe(value -> System.out.println("  " + value));

    }
}