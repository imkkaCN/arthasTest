package cn.imkka.test.arthas.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 慢方法调用场景
 *
 * <p>模拟一个业务方法调用链，其中某一层调用特别慢。
 * 用于练习使用 Arthas 的 {@code trace} 命令逐层定位耗时。
 */
@Service
public class SlowService {

    /**
     * 入口方法，调用链：entry -> step1 -> step2 -> step3(slow)
     */
    public String entry(String requestId) {
        System.out.println("[SlowService] entry 开始，requestId=" + requestId);
        step1(requestId);
        String result = "处理完成，requestId=" + requestId;
        System.out.println("[SlowService] entry 结束，result=" + result);
        return result;
    }

    private void step1(String requestId) {
        System.out.println("[SlowService] step1 执行中...");
        sleep(100);
        step2(requestId);
    }

    private void step2(String requestId) {
        System.out.println("[SlowService] step2 执行中...");
        sleep(200);
        step3(requestId);
    }

    /**
     * 这里是真正慢的方法，耗时 2 秒
     */
    private void step3(String requestId) {
        System.out.println("[SlowService] step3 执行中（这里很慢）...");
        sleep(2000);
    }

    private void sleep(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
