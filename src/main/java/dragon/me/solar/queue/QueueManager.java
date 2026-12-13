package dragon.me.solar.queue;

import dragon.me.solar.configs.records.QueueRecord;
import dragon.me.solar.configs.records.QueuesRecord;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

public class QueueManager {

    public Map<String, InMemoryQueue> queueManagerMap = new HashMap<>();

    public QueueManager() {}

    public void load(QueuesRecord queues) {

        queueManagerMap.keySet().retainAll(queues.queues().keySet());

        for (Map.Entry<String, QueueRecord> entry : queues.queues().entrySet()) {
            QueueRecord saved = entry.getValue();

            InMemoryQueue queue =
                    queueManagerMap.computeIfAbsent(entry.getKey(), id -> new InMemoryQueue(id, saved.kit()));

            queue.kitId = saved.kit();
            queue.flags = saved.flags();
            queue.isEnabled = saved.isEnabled();
        }
    }

    public @Nullable InMemoryQueue get(String queueName) {

        return queueManagerMap.get(queueName);
    }

    public boolean create(InMemoryQueue queue) {

        if (queueManagerMap.containsKey(queue.name)) {
            return false;
        }

        queueManagerMap.put(queue.name, queue);

        return true;
    }

    public void deleteQueue(InMemoryQueue queue) {
        queueManagerMap.remove(queue.name);
    }
}
