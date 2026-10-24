package dragon.me.solar.api.kit;

import java.util.Optional;
import org.bukkit.entity.Player;

/**
 *
 * KitAPI is the manager of the kits.
 */
public interface KitAPI {

    /**
     * Gets the kit by the ID/name of it.
     * @param name the name of the kit
     * @return a reference to the kit.
     */
    Optional<Kit> getKit(String name);

    /**
     * Gives the effects and the items to the specified player
     * This will give the player the DEFAULT kit layout.
     * @param kit the kit reference (which contains the items and the effects)
     * @param player the player who is referenced
     */
    void applyKit(Kit kit, Player player);

    /**
     * Gives the effects and items to the specified player.
     * This will give the player the layout for that kit if the player already has a kit.
     * @param kit the kit reference
     * @param player the player reference
     */
    void applyLayoutKit(Kit kit, Player player);
}
