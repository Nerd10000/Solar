package dragon.me.solar.listeners;

import dragon.me.solar.Solar;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.utils.MatchStageEnum;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

/**
 * EntityDamageListener
 */
public class EntityDamageListener implements Listener {

    @EventHandler
    public void onDamage(EntityDamageEvent e) {

        if (e.getEntity() instanceof Player p) {

            if (!Solar.context().matchManager.isPlayerInAMatch(p.getUniqueId())) {
                return;
            }

            InMemoryMatch match = Solar.context().matchManager.getMatchByMember(p.getUniqueId());

            if (match == null) return;

            if (match.getStage() == MatchStageEnum.ONGOING) return;

            e.setCancelled(true);
        }
    }
}
