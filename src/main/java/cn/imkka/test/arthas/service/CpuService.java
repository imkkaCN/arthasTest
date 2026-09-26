package cn.imkka.test.arthas.service;

import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * CPU 飙高场景
 *
 * <p>触发后会启动一个线程进行无意义的密集计算，导致 CPU 使用率飙升。
 * 用于练习使用 Arthas 的 {@code thread} 命令定位高 CPU 线程。
 */
@Service
public class CpuService {

    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 启动一个高 CPU 线程，持续做大量计算
     */
    public void startCpuBurn() {
        if (running.compareAndSet(false, true)) {
            Thread thread = new Thread(() -> {
                System.out.println("[CpuService] 高 CPU 计算线程已启动，线程名: " + Thread.currentThread().getName());
                BigInteger result = BigInteger.ZERO;
                long i = 0;
                while (running.get()) {
                    // 密集计算：不断求大整数的幂
                    result = result.add(BigInteger.valueOf(i).modPow(BigInteger.valueOf(31), BigInteger.valueOf(999999937L)));
                    i++;
                    if (i % 1000000L == 0) {
                        // 打个日志，方便观察
                        System.out.println("[CpuService] 已计算 " + i + " 次，当前 result=" + result);
                    }
                }
                System.out.println("[CpuService] 高 CPU 计算线程已停止");
            }, "cpu-burn-thread");
            thread.setDaemon(true);
            thread.start();
        }
    }

    /**
     * 停止高 CPU 线程
     */
    public void stopCpuBurn() {
        running.set(false);
    }

    public boolean isRunning() {
        return running.get();
    }
}
