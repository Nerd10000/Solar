package dragon.me.solar.hooks.api.kit;

import dragon.me.solar.Solar;
import dragon.me.solar.api.kit.Kit;
import dragon.me.solar.api.kit.KitAPI;
import dragon.me.solar.hooks.api.ApiThreadGuard;
import dragon.me.solar.kit.KitManager;
import dragon.me.solar.kit.KitService;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class KitApiImpl implements KitAPI {

    private final KitManager kitManager;
    private final KitService kitService;

    public KitApiImpl(KitManager kitManager, KitService kitService) {
        this.kitManager = kitManager;
        this.kitService = kitService;
    }

    @Override
    public Optional<Kit> getKit(String name) {
        ApiThreadGuard.requireServerThread("Kit lookup");
        return Optional.ofNullable(kitManager.getKit(name)).map(KitImpl::new);
    }

    @Override
    public void applyKit(Kit kit, Player player) {
        ApiThreadGuard.requireServerThread("Kit application");
        player.getInventory().clear();
        if (!kit.getItems().isEmpty()) {
            player.getInventory()
                    .setStorageContents(kit.getItems().stream()
                            .map(item -> item == null ? null : item.clone())
                            .toArray(ItemStack[]::new));
        }

        if (!kit.getArmor().isEmpty()) {
            player.getInventory()
                    .setArmorContents(kit.getArmor().stream()
                            .map(item -> item == null ? null : item.clone())
                            .toArray(ItemStack[]::new));
        }

        player.getInventory()
                .setItemInOffHand(
                        kit.getOffhand() == null ? null : kit.getOffhand().clone());
        player.clearActivePotionEffects();

        for (PotionEffect effect : kit.getPotionEffects()) {
            player.addPotionEffect(effect);
        }
    }

    @Override
    public CompletableFuture<Void> applyLayoutKit(Kit kit, Player player) {
        ApiThreadGuard.requireServerThread("Kit layout application");
        return kitService.loadLayout(player.getUniqueId(), kit.getName()).thenCompose(layout -> {
            CompletableFuture<Void> applied = new CompletableFuture<>();
            Bukkit.getScheduler().runTask(Solar.instance(), () -> {
                if (!player.isOnline()) {
                    applied.completeExceptionally(new IllegalStateException(
                            "Cannot apply a kit layout to offline player " + player.getUniqueId()));
                    return;
                }
                try {
                    if (layout == null) {
                        applyKit(kit, player);
                    } else {
                        kitService.applyLayoutKit(player, kit.getName(), layout);
                    }
                    applied.complete(null);
                } catch (RuntimeException exception) {
                    applied.completeExceptionally(exception);
                }
            });
            return applied;
        });
    }
}
