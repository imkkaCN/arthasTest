package cn.imkka.test.arthas.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 死锁场景
 *
 * <p>启动两个线程，线程 A 先持有 lock1 再尝试获取 lock2，
 * 线程 B 先持有 lock2 再尝试获取 lock1，从而形成死锁。
 * 用于练习使用 Arthas 的 {@code thread -b} 命令检测死锁。
 */
@Service
public class DeadlockService {

    private final Object lock1 = new Object();
    private final Object lock2 = new Object();
    private final AtomicBoolean running = new AtomicBoolean(false);

    public void startDeadlock() {
        if (running.compareAndSet(false, true)) {
            Thread t1 = new Thread(() -> {
                System.out.println("[DeadlockService] 线程A 尝试获取 lock1");
                synchronized (lock1) {
                    System.out.println("[DeadlockService] 线程A 已持有 lock1，准备获取 lock2");
                    sleep(500);
                    synchronized (lock2) {
                        System.out.println("[DeadlockService] 线程A 同时持有 lock1 和 lock2");
                    }
                }
            }, "deadlock-thread-A");
            t1.setDaemon(true);

            Thread t2 = new Thread(() -> {
                System.out.println("[DeadlockService] 线程B 尝试获取 lock2");
                synchronized (lock2) {
                    System.out.println("[DeadlockService] 线程B 已持有 lock2，准备获取 lock1");
                    sleep(500);
                    synchronized (lock1) {
                        System.out.println("[DeadlockService] 线程B 同时持有 lock2 和 lock1");
                    }
                }
            }, "deadlock-thread-B");
            t2.setDaemon(true);

            t1.start();
            t2.start();
            System.out.println("[DeadlockService] 两个死锁线程已启动");
        }
    }

    public boolean isRunning() {
        return running.get();
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
