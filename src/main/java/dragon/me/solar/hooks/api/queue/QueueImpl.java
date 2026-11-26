package dragon.me.solar.hooks.api.queue;

import dragon.me.solar.api.queue.Queue;
import dragon.me.solar.api.queue.QueueFlags;
import dragon.me.solar.queue.InMemoryQueue;
import java.util.List;
import java.util.UUID;

public class QueueImpl implements Queue {

    private final String name;
    private final String kit;
    private final List<UUID> players;
    private final boolean enabled;
    private final QueueFlags flags;

    public QueueImpl(InMemoryQueue handle) {
        this.name = handle.name;
        this.kit = handle.kitId;
        this.players = List.copyOf(handle.queue);
        this.enabled = handle.isEnabled;
        this.flags = new QueueFlagsImpl(handle.flags);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getKit() {
        return kit;
    }

    @Override
    public java.util.List<UUID> getPlayers() {
        return players;
    }

    @Override
    public boolean getEnabled() {
        return enabled;
    }

    @Override
    public QueueFlags getFlags() {
        return flags;
    }
}
