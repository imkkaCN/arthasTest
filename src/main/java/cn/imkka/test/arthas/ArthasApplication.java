package cn.imkka.test.arthas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Arthas 排查问题练习项目启动类
 *
 * <p>本项目刻意制造了多种常见的线上问题场景，用于练习使用 Arthas 进行问题排查。
 * 启动后访问 http://localhost:8080/ 可以查看所有可用的问题场景接口。
 */
@SpringBootApplication
public class ArthasApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArthasApplication.class, args);
        System.out.println("============================================");
        System.out.println("  Arthas 练习项目已启动");
        System.out.println("  访问 http://localhost:8080/ 查看所有场景");
        System.out.println("============================================");
    }
}
