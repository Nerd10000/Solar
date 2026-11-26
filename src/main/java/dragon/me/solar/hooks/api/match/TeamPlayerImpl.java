package dragon.me.solar.hooks.api.match;

import dragon.me.solar.api.team.TeamPlayer;
import java.util.UUID;

public class TeamPlayerImpl implements TeamPlayer {

    private final UUID uuid;
    private final boolean alive;

    public TeamPlayerImpl(dragon.me.solar.match.player.TeamPlayer handle) {
        this.uuid = handle.uuid();
        this.alive = handle.isAlive();
    }

    @Override
    public UUID getUuid() {
        return uuid;
    }

    @Override
    public boolean getAlive() {
        return alive;
    }
}
