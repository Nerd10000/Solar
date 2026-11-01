package dragon.me.solar.listeners;

import dragon.me.solar.kit.InMemoryKit;
import dragon.me.solar.kit.KitManager;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.MatchManager;
import dragon.me.solar.match.utils.MatchStageEnum;
import io.github.khstov.stringveil.annotations.Obfuscate;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

@Obfuscate
public class PlayerMovementListener implements Listener {

    private final MatchManager matchManager;
    private final KitManager kitManager;

    public PlayerMovementListener(MatchManager matchManager, KitManager kitManager) {
        this.matchManager = matchManager;
        this.kitManager = kitManager;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {

        Player p = e.getPlayer();

        InMemoryMatch match = matchManager.getMatchByMember(p.getUniqueId());

        if (match == null) return;

        InMemoryKit inMemoryKit = kitManager.getKit(match.getKit());

        if (inMemoryKit == null) return;

        if (match.getStage() == MatchStageEnum.STARTING
                && inMemoryKit.flags.preventMovementBeforeStart()
                && !match.isFFA()) {

            Location location = e.getFrom();
            location.setYaw(e.getTo().getYaw());
            location.setPitch(e.getTo().getPitch());

            p.teleport(location);
        }
    }
}
