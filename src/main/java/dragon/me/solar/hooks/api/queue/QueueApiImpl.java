package dragon.me.solar.hooks.api.queue;

import dragon.me.solar.api.queue.Queue;
import dragon.me.solar.api.queue.QueueAPI;
import dragon.me.solar.api.queue.QueueJoinResult;
import dragon.me.solar.hooks.api.ApiThreadGuard;
import dragon.me.solar.queue.QueueManager;
import dragon.me.solar.queue.QueueService;
import java.util.List;
import java.util.Optional;

public class QueueApiImpl implements QueueAPI {

    private final QueueManager queueManager;
    private final QueueService queueService;

    public QueueApiImpl(QueueManager queueManager, QueueService queueService) {
        this.queueManager = queueManager;
        this.queueService = queueService;
    }

    @Override
    public Optional<Queue> getQueue(String name) {
        ApiThreadGuard.requireServerThread("Queue lookup");
        return Optional.ofNullable(queueManager.get(name)).map(QueueImpl::new);
    }

    @Override
    public List<Queue> getQueues() {
        ApiThreadGuard.requireServerThread("Queue lookup");
        return queueManager.queueManagerMap.values().stream()
                .<Queue>map(QueueImpl::new)
                .toList();
    }

    @Override
    public QueueJoinResult join(java.util.UUID playerId, String queueName) {
        ApiThreadGuard.requireServerThread("Queue join");
        return queueService.joinQueue(playerId, queueName);
    }

    @Override
    public boolean leave(java.util.UUID playerId, String queueName) {
        ApiThreadGuard.requireServerThread("Queue leave");
        return queueService.leaveQueue(playerId, queueName);
    }
}
