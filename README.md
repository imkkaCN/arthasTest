# Arthas 排查问题练习项目

本项目是一个专门用于练习 **Arthas** 线上问题排查的 Spring Boot 应用。它刻意制造了多种常见的线上问题场景（CPU 飙高、慢方法、死锁、内存泄漏、异常等），并提供对应的 HTTP 接口，方便你在本地复现并用 Arthas 排查。

> Arthas 是 Alibaba 开源的 Java 线上诊断工具，可以在不重启应用的情况下，查看方法调用参数/返回值、监控方法耗时、定位死锁、生成堆转储等。

---

## 一、环境准备

| 工具 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 1.8+ | 本项目使用 Java 8 |
| Maven | 3.6+ | 构建项目 |
| Arthas | 最新版 | 见下方下载方式 |

### 1.1 启动本项目

```bash
# 在项目根目录执行
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn clean package -DskipTests
java -jar target/arthasTest-1.0-SNAPSHOT.jar
```

启动成功后访问：http://localhost:8080/ ，可以看到所有可用的问题场景接口。

### 1.2 下载并启动 Arthas

**方式一：官方推荐（as.sh 一键脚本）**

```bash
curl -O https://arthas.aliyun.com/arthas-boot.jar
java -jar arthas-boot.jar
```

**方式二：使用全量包**

```bash
# 下载最新版本（以 3.7.2 为例，可到 GitHub 查看最新版）
wget https://github.com/alibaba/arthas/releases/download/arthas-all-3.7.2/arthas-bin.zip
unzip arthas-bin.zip -d arthas
cd arthas
./as.sh
```

启动 `arthas-boot.jar` 后，会列出当前机器上所有的 Java 进程，输入本项目对应的进程编号回车即可 attach 成功。

> 提示：如果 attach 失败，尝试用 `sudo` 运行，或确保运行 Arthas 的用户和运行 Java 进程的用户一致。

---

## 二、可用接口一览

| 场景 | 接口 | 说明 |
|------|------|------|
| 首页 | `GET /` | 列出所有接口 |
| CPU 飙高 | `GET /cpu/start` `/cpu/stop` | 启动/停止高 CPU 线程 |
| 慢方法 | `GET /slow/test` | 调用一个耗时约 2.3 秒的方法链 |
| 死锁 | `GET /deadlock/start` | 触发两个线程死锁 |
| 内存泄漏 | `GET /memory/start` `/memory/stop` `/memory/clear` | 启动/停止/清空间泄漏 |
| 异常 | `GET /exception/order/{id}` | id 为负抛异常，id=0 抛另一种异常 |
| NPE | `GET /exception/npe?name=xxx` | 不传 name 触发 NPE |
| 计数器 | `GET /counter/increment?username=tom` | 普通业务，用于 watch/ognl 练习 |
| 计数器 | `GET /counter/get` `/counter/reset` | 查看/重置计数器 |

---

## 三、Arthas 常用命令速查

| 命令 | 作用 |
|------|------|
| `dashboard` | 实时查看线程、内存、GC 等概览 |
| `thread` | 查看线程栈，`thread -b` 检测死锁，`thread -n 3` 查看最忙的 3 个线程 |
| `trace` | 跟踪方法内部调用路径及耗时 |
| `watch` | 观察方法入参、返回值、异常 |
| `monitor` | 监控方法调用次数、成功率、耗时统计 |
| `ognl` | 执行 ognl 表达式，查看字段/调用方法 |
| `heapdump` | 生成堆转储文件 |
| `jad` | 反编译类源码 |
| `sc` | 查看已加载的类 |
| `sm` | 查看类的方法信息 |
| `redefine` | 热更新 class |
| `quit` / `stop` | 退出 Arthas |

---

## 四、场景排查实战

### 场景 1：CPU 飙高

**问题现象**：应用响应变慢，机器 CPU 使用率居高不下。

**复现步骤**：
1. 访问 `GET /cpu/start` 启动高 CPU 线程。
2. 等待几秒，此时 CPU 使用率会明显升高。

**Arthas 排查**：

```bash
# 1. 进入 dashboard，观察 CPU 列，找到占用最高的线程
dashboard
# 按 q 退出

# 2. 查看 CPU 使用率最高的 3 个线程及其栈
thread -n 3

# 3. 或者直接根据 dashboard 里看到的线程 id（比如线程 id=12）查看其栈
thread 12
```

**预期结果**：能看到 `cpu-burn-thread` 线程，栈中显示在 `CpuService.lambda$startCpuBurn$0` 中做 `BigInteger.modPow` 计算。

**恢复**：访问 `GET /cpu/stop` 停止高 CPU 线程。

---

### 场景 2：慢方法定位

**问题现象**：某个接口响应特别慢，但不知道慢在哪一层。

**复现步骤**：
1. 访问 `GET /slow/test`，该接口大约耗时 2.3 秒。

**Arthas 排查**：

```bash
# 1. 跟踪 SlowService.entry 方法内部各层调用耗时
trace cn.imkka.test.arthas.service.SlowService entry

# 2. 再次访问 GET /slow/test，观察 Arthas 输出
```

**预期结果**：输出类似：

```
`---[2300ms] cn.imkka.test.arthas.service.SlowService:entry()
    `---[2200ms] cn.imkka.test.arthas.service.SlowService:step1()
        `---[2100ms] cn.imkka.test.arthas.service.SlowService:step2()
            `---[2000ms] cn.imkka.test.arthas.service.SlowService:step3()
```

可以一眼看出 `step3` 是最慢的方法。

> 提示：`trace` 命令默认只跟踪一层。如果要跟踪多层，可以加 `--skipJDKMethod false` 或使用 `-E` 正则匹配多个类。

---

### 场景 3：死锁检测

**问题现象**：应用部分功能卡死，线程互相等待。

**复现步骤**：
1. 访问 `GET /deadlock/start` 触发死锁。

**Arthas 排查**：

```bash
# 一键检测死锁
thread -b
```

**预期结果**：Arthas 会直接输出死锁信息，包括：
- 哪个线程持有哪把锁，等待哪把锁
- 死锁线程的调用栈

```
"deadlock-thread-A" Id=... RUNNABLE
    at cn.imkka.test.arthas.service.DeadlockService.lambda$startDeadlock$0(DeadlockService.java:32)
    - 持有 <0x...> (a java.lang.Object)  [lock1]
    - 等待 <0x...> (a java.lang.Object)  [lock2]

"deadlock-thread-B" Id=... RUNNABLE
    ...
    - 持有 lock2
    - 等待 lock1
```

> `thread -b` 是 Arthas 的王牌命令之一，能自动找出阻塞其他线程的线程。

---

### 场景 4：内存泄漏 / OOM

**问题现象**：应用运行一段时间后频繁 Full GC，甚至 OOM。

**复现步骤**：
1. 访问 `GET /memory/start` 启动内存泄漏线程（每秒约泄漏 10MB）。

**Arthas 排查**：

```bash
# 1. 查看内存和 GC 情况，观察堆内存是否持续增长
dashboard
# 关注 memory 区的 heap_used 列

# 2. 生成堆转储文件（hprof），用 MAT 或 JVisualVM 分析
heapdump /tmp/heap.hprof

# 3. 也可以只 dump live 对象（更快）
heapdump --live /tmp/heap-live.hprof
```

**分析 hprof 文件**：
```bash
# macOS 自带 jvisualvm，或用 Eclipse MAT
jvisualvm
# 文件 -> 装入 -> 选择 /tmp/heap.hprof
# 查看 Dominator Tree，找到占用内存最多的对象
```

**预期结果**：在 Dominator Tree 中能看到 `MemoryLeakService.LEAK_LIST` 这个 `ArrayList` 持有大量 `byte[]`。

**恢复**：访问 `GET /memory/stop` 停止泄漏，再访问 `GET /memory/clear` 清空数据。

---

### 场景 5：观察方法参数、返回值与异常

**问题现象**：想知道线上某个方法的入参是什么、返回了什么、有没有抛异常，但不想改代码加日志。

**复现步骤**：
1. 访问 `GET /exception/order/-1` 会抛 `IllegalArgumentException`。
2. 访问 `GET /exception/npe`（不传 name）会抛 `NullPointerException`。

**Arthas 排查**：

```bash
# 1. 观察方法的入参、返回值、异常（4 个维度：params/returnObj/throwExp/target）
watch cn.imkka.test.arthas.service.ExceptionService queryOrder "{params, returnObj, throwExp}" -x 3

# 2. 然后访问 GET /exception/order/123 和 GET /exception/order/-1，对比输出

# 3. 只观察异常情况（抛出异常时才输出）
watch cn.imkka.test.arthas.service.ExceptionService queryOrder "{params, throwExp}" -e -x 2
```

**参数说明**：
- `params`：方法入参数组
- `returnObj`：方法返回值
- `throwExp`：抛出的异常
- `-x 3`：展开层级为 3 层
- `-e`：只在方法抛异常时触发

**观察 NPE**：
```bash
watch cn.imkka.test.arthas.service.ExceptionService parseUser "{params, throwExp}" -e -x 2
# 然后访问 GET /exception/npe
```

---

### 场景 6：监控方法调用统计

**问题现象**：想了解某个方法每分钟被调用多少次、平均耗时多少、成功率多少。

**复现步骤**：
1. 多次访问 `GET /counter/increment?username=tom`。

**Arthas 排查**：

```bash
# 监控 CounterService.increment 方法，每 5 秒输出一次统计
monitor -c 5 cn.imkka.test.arthas.service.CounterService increment
```

**预期输出**（每 5 秒一次）：
```
 timestamp            class                                   method       total   success  fail  avg-rt(ms)  fail-rate
---------------------------------------------------------------------------------------------------------------
 2024-01-01 12:00:00  cn.imkka.test.arthas.service.CounterService  increment   12      12      0      1.23       0.00%
```

**字段含义**：
- `total`：调用总次数
- `success` / `fail`：成功/失败次数
- `avg-rt`：平均响应时间
- `fail-rate`：失败率

---

### 场景 7：用 ognl 查看字段 / 调用方法

**问题现象**：想查看某个 Spring Bean 的内部字段值，或者直接调用某个方法，但不想通过 HTTP 接口。

**Arthas 排查**：

```bash
# 1. 先找到 CounterService 的 Spring Bean（通过 ApplicationContext）
# 先获取 Spring 的 ApplicationContext
ognl '@org.springframework.web.context.ContextLoader@currentWebApplicationContext'

# 2. 获取 CounterService Bean 并查看 count 字段
ognl '@cn.imkka.test.arthas.service.CounterService@count'
# 注意：CounterService 是单例 Bean，但 count 是实例字段，需要先拿到实例

# 更可靠的方式：通过 ApplicationContext 获取 Bean
ognl -x 2 '#context=@org.springframework.web.context.ContextLoader@currentWebApplicationContext, #bean=#context.getBean("counterService"), #bean.count'

# 3. 直接调用 Bean 的方法
ognl '#context=@org.springframework.web.context.ContextLoader@currentWebApplicationContext, #bean=#context.getBean("counterService"), #bean.getCount()'

# 4. 调用 increment 方法
ognl '#context=@org.springframework.web.context.ContextLoader@currentWebApplicationContext, #bean=#context.getBean("counterService"), #bean.increment("ognl-user")'
```

> 提示：如果 `ContextLoader` 拿不到（Spring Boot 内置 Tomcat 场景），可以尝试通过 `sc` 找到持有 ApplicationContext 的类，或者用 `vmtool`：
> ```bash
> vmtool --action getInstances --className org.springframework.context.ApplicationContext
> ```

---

### 场景 8：反编译 & 热更新

**问题现象**：线上运行的代码和本地不一致，想确认实际运行的字节码；或者想不重启就修复一个小问题。

**Arthas 排查**：

```bash
# 1. 反编译 SlowService，确认线上实际运行的代码
jad cn.imkka.test.arthas.service.SlowService

# 2. 查看类的所有方法
sm cn.imkka.test.arthas.service.SlowService

# 3. 查看类的类加载器
sc -d cn.imkka.test.arthas.service.SlowService
```

**热更新（redefine）**：

```bash
# 1. 先反编译出源码
jad --source-only cn.imkka.test.arthas.service.SlowService > /tmp/SlowService.java

# 2. 修改源码（比如把 step3 的 sleep 从 2000 改成 100）

# 3. 编译（需要 arthas 的 mc 命令，或本地 javac）
mc -d /tmp/output /tmp/SlowService.java

# 4. 热更新
redefine /tmp/output/cn/imkka/test/arthas/service/SlowService.class
```

> 注意：`redefine` 不允许修改方法签名和增删字段，只允许修改方法体。

---

## 五、退出 Arthas

```bash
# 退出当前 Arthas 客户端（不影响目标进程）
quit

# 完全停止 Arthas 服务端（会 detach 目标进程）
stop
```

---

## 六、注意事项

1. **内存泄漏和 CPU 飙高场景**请及时停止，避免把机器资源耗尽。
2. Arthas attach 的进程需要和 Arthas 运行在**同一用户**下，否则可能权限不足。
3. `redefine` 热更新后，JVM 重启会恢复原状，生产环境请谨慎使用。
4. 本项目仅用于学习，请勿用于生产环境。

---

## 参考资料

- Arthas 官方文档：https://arthas.aliyun.com/doc/
- Arthas GitHub：https://github.com/alibaba/arthas
- Arthas 在线教程：https://arthas.aliyun.com/doc/advanced-use.html
