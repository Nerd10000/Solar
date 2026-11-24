package dragon.me.solar.listeners;

import dragon.me.solar.Solar;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.kit.InMemoryKit;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.utils.MatchStageEnum;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;

public class PlayerNaturalRegenListener implements Listener {

    @EventHandler
    public void onRegen(EntityRegainHealthEvent e) {

        if (e.getEntity() instanceof Player p) {
            InMemoryMatch match = Solar.context().matchManager.getMatchByMember(p.getUniqueId());

            if (match != null && match.getStage() == MatchStageEnum.ONGOING) {

                InMemoryKit inMemoryKit = Solar.context().kitService.getKit(match.getKit());

                if (inMemoryKit == null) return;

                if (!inMemoryKit.flags.get(KitFlagKeys.NATURAL_REGENERATION)) {
                    if (e.getRegainReason() == EntityRegainHealthEvent.RegainReason.SATIATED) {
                        e.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent e) {

        if (e.getEntity() instanceof Player p) {
            InMemoryMatch match = Solar.context().matchManager.getMatchByMember(p.getUniqueId());

            if (match != null && match.getStage() == MatchStageEnum.ONGOING) {

                InMemoryKit inMemoryKit = Solar.context().kitService.getKit(match.getKit());

                if (inMemoryKit == null) return;

                if (!inMemoryKit.flags.get(KitFlagKeys.HUNGER_LOSS)) {

                    e.setCancelled(true);
                }
            }
        }
    }
}
