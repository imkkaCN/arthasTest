package cn.imkka.test.arthas.service;

import org.springframework.stereotype.Service;

/**
 * 异常抛出场景
 *
 * <p>业务方法在某些参数下会抛出异常，用于练习使用 Arthas 的
 * {@code watch} 命令观察异常堆栈、方法入参和返回值。
 */
@Service
public class ExceptionService {

    /**
     * 根据 id 查询订单，id 为负数时抛出异常
     */
    public String queryOrder(int id) {
        System.out.println("[ExceptionService] 查询订单，id=" + id);
        if (id < 0) {
            throw new IllegalArgumentException("订单 id 不能为负数: " + id);
        }
        if (id == 0) {
            throw new IllegalStateException("订单不存在: " + id);
        }
        return "订单详情: id=" + id + ", amount=99.9";
    }

    /**
     * 模拟一个可能 NPE 的方法
     */
    public String parseUser(String name) {
        System.out.println("[ExceptionService] 解析用户，name=" + name);
        // 如果 name 为 null，这里会抛 NPE
        return "用户: " + name.toUpperCase();
    }
}
