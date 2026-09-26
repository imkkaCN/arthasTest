package cn.imkka.test.arthas.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 普通业务场景
 *
 * <p>提供一个正常的计数器服务，用于练习 Arthas 的
 * {@code watch}（观察入参/返回值）、{@code monitor}（监控调用次数）、
 * {@code ognl}（查看字段/调用方法）等命令。
 */
@Service
public class CounterService {

    // 计数器字段，可通过 ognl 查看
    private final AtomicInteger count = new AtomicInteger(0);

    // 用户信息 Map，可通过 ognl 查看内部数据
    private final Map<String, Integer> userVisitMap = new HashMap<>();

    /**
     * 增加计数并返回当前值
     */
    public int increment(String username) {
        int current = count.incrementAndGet();
        userVisitMap.merge(username, 1, Integer::sum);
        System.out.println("[CounterService] 用户 " + username + " 访问，当前总计数=" + current);
        return current;
    }

    /**
     * 获取当前计数
     */
    public int getCount() {
        return count.get();
    }

    /**
     * 获取用户访问次数
     */
    public Map<String, Integer> getUserVisitMap() {
        return userVisitMap;
    }

    /**
     * 重置计数器
     */
    public void reset() {
        count.set(0);
        userVisitMap.clear();
        System.out.println("[CounterService] 计数器已重置");
    }
}
