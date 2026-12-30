package com.example.javaschoolresourcemanagement.common.util;

import com.example.javaschoolresourcemanagement.common.BusinessException;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 全局异步线程池工具（任务 17）
 * <p>
 * 手工 new ThreadPoolExecutor，七个参数全部显式给出，便于说清「为什么这么配」：
 * <ul>
 *   <li>corePoolSize = 2：本项目的异步任务只有「日志写盘」和「统计聚合」两类，常驻 2 个线程足够；</li>
 *   <li>maximumPoolSize = 4：突发时最多扩到 4 个，避免压测/并发提交时把机器打满；</li>
 *   <li>keepAliveTime = 60s：非核心线程空闲一分钟后回收；</li>
 *   <li>workQueue = ArrayBlockingQueue(200)：有界队列，防止任务无限堆积导致 OOM；</li>
 *   <li>handler = CallerRunsPolicy：队列满时退回调用线程自己执行，保证日志绝不丢；</li>
 *   <li>threadFactory：守护线程 + 命名 async-pool-N，JVM 能正常退出、日志里能认出线程来源。</li>
 * </ul>
 * 线程池由静态块注册 JVM 关闭钩子，程序异常退出时也会尝试把队列排干。
 *
 * @author 12421
 */
public final class ThreadPoolUtil {

    /** 核心线程数 */
    private static final int CORE_POOL_SIZE = 2;
    /** 最大线程数 */
    private static final int MAX_POOL_SIZE = 4;
    /** 空闲线程存活时间（秒） */
    private static final long KEEP_ALIVE_SECONDS = 60L;
    /** 有界任务队列容量 */
    private static final int QUEUE_CAPACITY = 200;
    /** 优雅关闭时等待队列中任务执行完成的最长时间（秒） */
    private static final long SHUTDOWN_WAIT_SECONDS = 5L;

    private static final ThreadPoolExecutor POOL;

    static {
        AtomicInteger counter = new AtomicInteger(1);
        ThreadFactory factory = runnable -> {
            Thread thread = new Thread(runnable, "async-pool-" + counter.getAndIncrement());
            // 守护线程：不阻止 JVM 退出
            thread.setDaemon(true);
            return thread;
        };
        POOL = new ThreadPoolExecutor(
                CORE_POOL_SIZE,
                MAX_POOL_SIZE,
                KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(QUEUE_CAPACITY),
                factory,
                new ThreadPoolExecutor.CallerRunsPolicy());

        // JVM 关闭钩子：正常退出、Ctrl+C 都尽量把队列里的写盘任务做完
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (!POOL.isShutdown()) {
                shutdown();
            }
        }, "async-pool-shutdown-hook"));
    }

    private ThreadPoolUtil() {
    }

    /** 提交无返回值的异步任务（日志写盘用） */
    public static void submit(Runnable task) {
        POOL.submit(task);
    }

    /** 提交有返回值的异步任务 */
    @SuppressWarnings("unused")
    public static <T> Future<T> submit(Callable<T> task) {
        return POOL.submit(task);
    }

    /**
     * 提交任务并同步等待结果（统计聚合用）。
     * <p>
     * 超时不会无限挂住调用线程，直接抛业务异常由上层转成 Result.fail。
     */
    public static <T> T submitAndWait(Callable<T> task, long timeoutSeconds) {
        Future<T> future = POOL.submit(task);
        try {
            return future.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new BusinessException("后台统计任务执行超时（超过 " + timeoutSeconds + " 秒）");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("后台统计任务被中断");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof BusinessException businessException) {
                throw businessException;
            }
            throw new BusinessException("后台统计任务执行失败：" + (cause == null ? e.getMessage() : cause.getMessage()));
        }
    }

    /** 优雅关闭：不再接新任务，等待已有任务执行完，最多 5 秒 */
    public static void shutdown() {
        int pending = getQueueSize();
        if (pending > 0) {
            System.out.println("[线程池] 关闭前仍有 " + pending + " 个任务排队，等待其执行完成…");
        }
        POOL.shutdown();
        try {
            if (!POOL.awaitTermination(SHUTDOWN_WAIT_SECONDS, TimeUnit.SECONDS)) {
                POOL.shutdownNow();
            }
        } catch (InterruptedException e) {
            POOL.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /** 已完成任务数（压测时用来证明异步任务确实跑完了） */
    @SuppressWarnings("unused")
    public static long getCompletedTaskCount() {
        return POOL.getCompletedTaskCount();
    }

    /** 当前线程数 */
    @SuppressWarnings("unused")
    public static int getPoolSize() {
        return POOL.getPoolSize();
    }

    /** 正在执行的任务数 */
    @SuppressWarnings("unused")
    public static int getActiveCount() {
        return POOL.getActiveCount();
    }

    /** 排队中的任务数 */
    public static int getQueueSize() {
        return POOL.getQueue().size();
    }

    /** 是否已关闭 */
    @SuppressWarnings("unused")
    public static boolean isShutdown() {
        return POOL.isShutdown();
    }
}
