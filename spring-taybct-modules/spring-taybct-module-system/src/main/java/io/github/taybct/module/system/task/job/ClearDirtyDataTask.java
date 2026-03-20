package io.github.taybct.module.system.task.job;

import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.common.message.scheduledlog.ScheduledLogDTO;
import io.github.taybct.module.system.service.ISysRolePermissionService;
import io.github.taybct.scheduledLogCentralized.collector.ScheduledLogCollector;
import io.github.taybct.scheduledLogCentralized.util.RedisScheduledJobTemplate;
import io.github.taybct.tool.core.annotation.Scheduler;
import io.github.taybct.tool.core.message.IMessageSendService;
import io.github.taybct.tool.scheduling.job.RedisScheduledTaskJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Map;
import java.util.function.Consumer;

/**
 * 清理权限脏数据任务
 *
 * @author xijieyin <br> 2022/11/1 11:37
 * @since 1.1.0
 */
@Slf4j
@Scheduler("clearDirtyData")
public class ClearDirtyDataTask extends RedisScheduledTaskJob {

    final ISysRolePermissionService sysRolePermissionService;

    @Resource
    private IMessageSendService messageSendService;

    @Resource
    private ScheduledLogCollector scheduledLogCollector;

    @Override
    protected Consumer<JSONObject> getLogRecorder() {
        return json -> messageSendService.send(new ScheduledLogDTO(json));
    }

    public ClearDirtyDataTask(RedisTemplate<String, String> redisTemplate
            , Environment env
            , ISysRolePermissionService sysRolePermissionService) {
        super(redisTemplate, env);
        this.sysRolePermissionService = sysRolePermissionService;
    }

    @Override
    public void run(Map<String, Object> params) {
        RedisScheduledJobTemplate.execute("clearDirtyData", () -> {
            log.debug("clearDirtyData => 当前线程名称 {} ", Thread.currentThread().getName());
            log.debug(">>>>>> 清理权限脏数据任务开始 >>>>>> ");
            sysRolePermissionService.clearDirtyData();
            log.debug(">>>>>>  清理权限脏数据任务结束 >>>>>> ");
        }, scheduledLogCollector);
    }

}
