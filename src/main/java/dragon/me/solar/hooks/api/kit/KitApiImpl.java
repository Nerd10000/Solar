package dragon.me.solar.hooks.api.kit;

import dragon.me.solar.Solar;
import dragon.me.solar.api.kit.Kit;
import dragon.me.solar.api.kit.KitAPI;
import dragon.me.solar.kit.KitManager;
import dragon.me.solar.kit.KitService;
import dragon.me.solar.utils.InventoryUtils;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

public class KitApiImpl implements KitAPI {

    private final KitManager kitManager;

    public KitApiImpl(KitManager kitManager, KitService kitService) {
        this.kitManager = kitManager;
    }

    @Override
    public Optional<Kit> getKit(String name) {
        return Optional.of(new KitImpl(kitManager.getKit(name)));
    }

    @Override
    public void applyKit(Kit kit, Player player) {

        if (kit == null) {
            return;
        }

        player.getInventory().clear();
        if (kit.getItems().length > 0) {
            player.getInventory().setStorageContents(kit.getItems());
        }

        if (kit.getArmor().length > 0) {
            player.getInventory().setArmorContents(kit.getArmor());
        }

        player.clearActivePotionEffects();

        for (PotionEffect effect : kit.getPotionEffects()) {
            player.addPotionEffect(effect);
        }
    }

    @Override
    public void applyLayoutKit(Kit kit, Player player) {
        Solar.context()
                .databaseManager
                .getLayoutById(player.getUniqueId(), kit.getName())
                .thenAccept(layout -> {
                    if (!player.isOnline()) return;

                    if (layout == null) {

                        applyKit(kit, player);
                        return;
                    }

                    try {
                        player.getInventory().clear();
                        player.getInventory().setStorageContents(InventoryUtils.deserialize(layout.getContents()));
                        player.getInventory().setArmorContents(InventoryUtils.deserialize(layout.getArmor()));
                        player.getInventory().setItemInOffHand(InventoryUtils.deserialize(layout.getOffhand())[0]);
                    } catch (IOException e) {

                        Solar.instance()
                                .getLogger()
                                .log(
                                        Level.SEVERE,
                                        "Failed to apply kit layout for " + player.getUniqueId() + " and kit "
                                                + kit.getName() + ". Error: ",
                                        e);
                    }
                });
    }
}
