package dragon.me.solar.api.events;

import dragon.me.solar.api.match.Match;
import dragon.me.solar.api.queue.Queue;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class QueueLeaveEvent extends MatchEvent {

    private static final @NotNull HandlerList handlers = new HandlerList();

    private final Queue queue;
    private final Player player;

    public QueueLeaveEvent(Match match, Queue queue, Player player) {
        super(match);
        this.queue = queue;
        this.player = player;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
