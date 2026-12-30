package com.example.javaschoolresourcemanagement.service.decorator;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

/**
 * 服务方法耗时记录器（配合 {@link TimingReserveService} 装饰器使用）
 * <p>
 * 负责把每次调用的耗时累计下来：调用次数、总耗时、平均耗时、最大耗时。
 * 用 {@link LongAdder} 与 {@link ConcurrentHashMap} 保证多线程累加安全，
 * 装饰器只负责「计时并上报」，统计细节不在装饰器里，职责单一。
 *
 * @author 12421
 */
public class ServiceCostRecorder {

    private final Map<String, MethodCost> costs = new ConcurrentHashMap<>();

    /** 记录一次调用耗时（纳秒） */
    public void record(String methodName, long nanos) {
        costs.computeIfAbsent(methodName, MethodCost::new).add(nanos);
    }

    /** 生成可直接打印的耗时报表，按总耗时降序 */
    public List<String> report() {
        return costs.values().stream()
                .sorted(Comparator.comparingLong(MethodCost::getTotalNanos).reversed())
                .map(MethodCost::toLine)
                .collect(Collectors.toList());
    }

    /** 被装饰方法的耗时统计项 */
    private static class MethodCost {

        private final String methodName;
        private final LongAdder count = new LongAdder();
        private final LongAdder totalNanos = new LongAdder();
        private volatile long maxNanos;

        MethodCost(String methodName) {
            this.methodName = methodName;
        }

        void add(long nanos) {
            count.increment();
            totalNanos.add(nanos);
            if (nanos > maxNanos) {
                maxNanos = nanos;
            }
        }

        long getCount() {
            return count.sum();
        }

        long getTotalNanos() {
            return totalNanos.sum();
        }

        String toLine() {
            long c = getCount();
            long total = getTotalNanos();
            double totalMs = total / 1_000_000.0;
            double avgMs = c == 0 ? 0.0 : totalMs / c;
            double maxMs = maxNanos / 1_000_000.0;
            return String.format("%-28s 调用 %3d 次，总耗时 %8.2f ms，平均 %6.2f ms，最大 %6.2f ms",
                    methodName, c, totalMs, avgMs, maxMs);
        }
    }
}
