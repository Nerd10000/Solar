package dragon.me.solar.api.events;

import dragon.me.solar.api.match.Match;
import dragon.me.solar.api.queue.Queue;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class QueueJoinEvent extends MatchEvent {

    private static final HandlerList handlers = new HandlerList();
    private final Player player;
    private final Queue queue;

    public QueueJoinEvent(Match match, Player player, Queue queue) {
        super(match);
        this.player = player;
        this.queue = queue;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return handlers;
    }

    public Player getPlayer() {
        return player;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public Queue getQueue() {
        return queue;
    }
}
