package com.example.fileplatform.executor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fileplatform.entity.ExecutorNode;
import com.example.fileplatform.enums.ExecutorStatus;
import com.example.fileplatform.mapper.ExecutorNodeMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@RequiredArgsConstructor
public class ExecutorRegistry {
    private final ExecutorNodeMapper executorNodeMapper;
    private final AtomicInteger roundRobin = new AtomicInteger();
    private String localExecutorId;
    @Value("${server.port}")
    private Integer port;

    @PostConstruct
    public void registerLocal() throws Exception {
        localExecutorId = "local-" + UUID.randomUUID();
        ExecutorNode node = new ExecutorNode();
        node.setExecutorId(localExecutorId);
        node.setHost(InetAddress.getLocalHost().getHostAddress());
        node.setPort(port);
        node.setStatus(ExecutorStatus.ONLINE);
        node.setCurrentLoad(0);
        node.setLastHeartbeatTime(LocalDateTime.now());
        executorNodeMapper.insert(node);
    }

    @Scheduled(fixedDelayString = "${platform.executor.heartbeat-interval-ms:10000}")
    public void heartbeat() {
        ExecutorNode node = executorNodeMapper.selectOne(new LambdaQueryWrapper<ExecutorNode>()
                .eq(ExecutorNode::getExecutorId, localExecutorId).last("limit 1"));
        if (node != null) {
            node.setStatus(node.getCurrentLoad() != null && node.getCurrentLoad() > 0 ? ExecutorStatus.BUSY : ExecutorStatus.ONLINE);
            node.setLastHeartbeatTime(LocalDateTime.now());
            executorNodeMapper.updateById(node);
        }
    }

    public String chooseRoundRobin() {
        List<ExecutorNode> nodes = onlineNodes();
        if (nodes.isEmpty()) {
            return localExecutorId;
        }
        return nodes.get(Math.abs(roundRobin.getAndIncrement()) % nodes.size()).getExecutorId();
    }

    public String chooseLeastLoad() {
        return onlineNodes().stream().min(Comparator.comparing(ExecutorNode::getCurrentLoad))
                .map(ExecutorNode::getExecutorId).orElse(localExecutorId);
    }

    public void increaseLoad(String executorId) {
        changeLoad(executorId, 1);
    }

    public void decreaseLoad(String executorId) {
        changeLoad(executorId, -1);
    }

    public List<ExecutorNode> onlineNodes() {
        return executorNodeMapper.selectList(new LambdaQueryWrapper<ExecutorNode>()
                .in(ExecutorNode::getStatus, ExecutorStatus.ONLINE, ExecutorStatus.BUSY));
    }

    private void changeLoad(String executorId, int delta) {
        ExecutorNode node = executorNodeMapper.selectOne(new LambdaQueryWrapper<ExecutorNode>()
                .eq(ExecutorNode::getExecutorId, executorId).last("limit 1"));
        if (node != null) {
            node.setCurrentLoad(Math.max(0, (node.getCurrentLoad() == null ? 0 : node.getCurrentLoad()) + delta));
            executorNodeMapper.updateById(node);
        }
    }
}
