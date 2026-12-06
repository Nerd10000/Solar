package dragon.me.solar.hooks.replays;

import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.player.TeamPlayer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import me.justindevb.replay.api.ReplayAPI;
import me.justindevb.replay.api.ReplayManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class BetterReplayHook {

    private final ReplayManager replayManager;

    public BetterReplayHook() {
        this.replayManager = Objects.requireNonNull(ReplayAPI.get(), "BetterReplay API is not initialized!");
    }

    private String getReplayName(InMemoryMatch match) {
        return "match_" + match.getStartMillis();
    }

    public void startReplay(InMemoryMatch match) {
        List<Player> players = new ArrayList<>();

        for (TeamPlayer teamPlayer : match.getMembers()) {
            Player player = Bukkit.getPlayer(teamPlayer.uuid());

            if (player != null && player.isOnline()) {
                players.add(player);
            }
        }

        if (players.isEmpty()) {
            Bukkit.getLogger().warning("[Solar] Cannot start replay: no online participants.");
            return;
        }

        String replayName = getReplayName(match);

        boolean started = replayManager.startRecording(replayName, players, -1);

        Bukkit.getLogger()
                .info("[Solar] Replay recording " + replayName
                        + " started: " + started
                        + " | Players: "
                        + players.stream().map(Player::getName).toList());
    }

    public void stopReplay(InMemoryMatch match) {
        String replayName = getReplayName(match);

        boolean stopped = replayManager.stopRecording(replayName, true);

        Bukkit.getLogger().info("[Solar] Replay recording " + replayName + " stopped: " + stopped);
    }
}
