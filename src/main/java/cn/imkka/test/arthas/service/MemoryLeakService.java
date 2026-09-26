package cn.imkka.test.arthas.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 内存泄漏场景
 *
 * <p>启动一个线程持续向一个 List 中添加对象，且从不释放，
 * 导致堆内存持续增长，最终可能 OOM。
 * 用于练习使用 Arthas 的 {@code dashboard}、{@code heapdump} 等命令排查内存问题。
 */
@Service
public class MemoryLeakService {

    // 这个静态集合不会被回收，模拟内存泄漏
    private static final List<byte[]> LEAK_LIST = new ArrayList<>();
    private final AtomicBoolean running = new AtomicBoolean(false);

    public void startLeak() {
        if (running.compareAndSet(false, true)) {
            Thread thread = new Thread(() -> {
                System.out.println("[MemoryLeakService] 内存泄漏线程已启动");
                while (running.get()) {
                    // 每次分配 1MB
                    byte[] data = new byte[1024 * 1024];
                    // 填充数据避免被 JIT 优化掉
                    for (int i = 0; i < data.length; i++) {
                        data[i] = (byte) (i % 128);
                    }
                    LEAK_LIST.add(data);
                    System.out.println("[MemoryLeakService] 已泄漏 " + LEAK_LIST.size() + " MB");
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                System.out.println("[MemoryLeakService] 内存泄漏线程已停止");
            }, "memory-leak-thread");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public void stopLeak() {
        running.set(false);
    }

    public boolean isRunning() {
        return running.get();
    }

    public int getLeakedSize() {
        return LEAK_LIST.size();
    }

    /**
     * 清空泄漏的内存（练习时用于恢复）
     */
    public void clear() {
        LEAK_LIST.clear();
        System.out.println("[MemoryLeakService] 已清空泄漏数据");
    }
}
