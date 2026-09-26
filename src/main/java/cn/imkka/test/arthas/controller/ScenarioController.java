package cn.imkka.test.arthas.controller;

import cn.imkka.test.arthas.service.CounterService;
import cn.imkka.test.arthas.service.CpuService;
import cn.imkka.test.arthas.service.DeadlockService;
import cn.imkka.test.arthas.service.ExceptionService;
import cn.imkka.test.arthas.service.MemoryLeakService;
import cn.imkka.test.arthas.service.SlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 所有问题场景的接口入口
 *
 * <p>访问根路径 / 可查看所有可用接口。
 */
@RestController
public class ScenarioController {

    @Autowired
    private CpuService cpuService;
    @Autowired
    private SlowService slowService;
    @Autowired
    private DeadlockService deadlockService;
    @Autowired
    private MemoryLeakService memoryLeakService;
    @Autowired
    private ExceptionService exceptionService;
    @Autowired
    private CounterService counterService;

    @GetMapping("/")
    public Map<String, String> index() {
        Map<String, String> apis = new LinkedHashMap<>();
        apis.put("首页", "GET /");
        apis.put("CPU飙高-启动", "GET /cpu/start");
        apis.put("CPU飙高-停止", "GET /cpu/stop");
        apis.put("慢方法调用", "GET /slow/test");
        apis.put("死锁-触发", "GET /deadlock/start");
        apis.put("内存泄漏-启动", "GET /memory/start");
        apis.put("内存泄漏-停止", "GET /memory/stop");
        apis.put("内存泄漏-清空", "GET /memory/clear");
        apis.put("异常-查询订单", "GET /exception/order/{id}  (id为负抛异常)");
        apis.put("异常-NPE", "GET /exception/npe?name=xxx  (不传name触发NPE)");
        apis.put("计数器-增加", "GET /counter/increment?username=tom");
        apis.put("计数器-查看", "GET /counter/get");
        apis.put("计数器-重置", "GET /counter/reset");
        return apis;
    }

    // ==================== CPU 飙高 ====================
    @GetMapping("/cpu/start")
    public String cpuStart() {
        cpuService.startCpuBurn();
        return "CPU 飙高线程已启动，当前状态: " + cpuService.isRunning();
    }

    @GetMapping("/cpu/stop")
    public String cpuStop() {
        cpuService.stopCpuBurn();
        return "CPU 飙高线程已停止，当前状态: " + cpuService.isRunning();
    }

    // ==================== 慢方法 ====================
    @GetMapping("/slow/test")
    public String slowTest() {
        return slowService.entry("req-" + System.currentTimeMillis());
    }

    // ==================== 死锁 ====================
    @GetMapping("/deadlock/start")
    public String deadlockStart() {
        deadlockService.startDeadlock();
        return "死锁线程已启动，当前状态: " + deadlockService.isRunning();
    }

    // ==================== 内存泄漏 ====================
    @GetMapping("/memory/start")
    public String memoryStart() {
        memoryLeakService.startLeak();
        return "内存泄漏线程已启动，当前状态: " + memoryLeakService.isRunning();
    }

    @GetMapping("/memory/stop")
    public String memoryStop() {
        memoryLeakService.stopLeak();
        return "内存泄漏线程已停止，当前状态: " + memoryLeakService.isRunning();
    }

    @GetMapping("/memory/clear")
    public String memoryClear() {
        memoryLeakService.clear();
        return "已清空泄漏数据，当前泄漏大小: " + memoryLeakService.getLeakedSize() + " MB";
    }

    // ==================== 异常 ====================
    @GetMapping("/exception/order/{id}")
    public String order(@PathVariable int id) {
        return exceptionService.queryOrder(id);
    }

    @GetMapping("/exception/npe")
    public String npe(String name) {
        return exceptionService.parseUser(name);
    }

    // ==================== 计数器（普通业务） ====================
    @GetMapping("/counter/increment")
    public String increment(String username) {
        if (username == null) {
            username = "anonymous";
        }
        int count = counterService.increment(username);
        return "计数 +1，当前总计数: " + count;
    }

    @GetMapping("/counter/get")
    public Map<String, Object> getCounter() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", counterService.getCount());
        result.put("userVisitMap", counterService.getUserVisitMap());
        return result;
    }

    @GetMapping("/counter/reset")
    public String resetCounter() {
        counterService.reset();
        return "计数器已重置";
    }
}
