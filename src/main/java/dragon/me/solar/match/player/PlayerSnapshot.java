package dragon.me.solar.match.player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class PlayerSnapshot {

    private final ItemStack[] contents;
    private final ItemStack[] armor;
    private final ItemStack offhand;
    private final List<PotionEffect> effects;
    private final int level;
    private final int totalExperience;
    private final float experienceProgress;
    private final double health;
    private final double maxHealth;
    private final int foodLevel;
    private final float saturation;
    private final float exhaustion;
    private final int fireTicks;
    private final boolean allowFlight;
    private final boolean flying;
    private final boolean invulnerable;
    private final GameMode gameMode;
    private final Location location;

    public PlayerSnapshot(
            ItemStack[] contents,
            ItemStack[] armor,
            ItemStack offhand,
            Collection<PotionEffect> effects,
            int level,
            int totalExperience,
            float experienceProgress,
            double health,
            double maxHealth,
            int foodLevel,
            float saturation,
            float exhaustion,
            int fireTicks,
            boolean allowFlight,
            boolean flying,
            boolean invulnerable,
            GameMode gameMode,
            Location location) {
        this.contents = cloneArray(contents);
        this.armor = cloneArray(armor);
        this.offhand = offhand != null && offhand.getType() != Material.AIR ? offhand.clone() : null;
        this.effects = new ArrayList<>(effects);
        this.level = level;
        this.totalExperience = totalExperience;
        this.experienceProgress = experienceProgress;
        this.health = health;
        this.maxHealth = maxHealth;
        this.foodLevel = foodLevel;
        this.saturation = saturation;
        this.exhaustion = exhaustion;
        this.fireTicks = fireTicks;
        this.allowFlight = allowFlight;
        this.flying = flying;
        this.invulnerable = invulnerable;
        this.gameMode = gameMode;
        this.location = location.clone();
    }

    public static PlayerSnapshot capture(Player player) {

        return new PlayerSnapshot(
                player.getInventory().getStorageContents(),
                player.getInventory().getArmorContents(),
                player.getInventory().getItemInOffHand(),
                player.getActivePotionEffects(),
                player.getLevel(),
                player.getTotalExperience(),
                player.getExp(),
                player.getHealth(),
                player.getMaxHealth(),
                player.getFoodLevel(),
                player.getSaturation(),
                player.getExhaustion(),
                player.getFireTicks(),
                player.getAllowFlight(),
                player.isFlying(),
                player.isInvulnerable(),
                player.getGameMode(),
                player.getLocation());
    }

    public void restore(Player player) {
        player.getInventory().clear();

        if (contents != null) {
            player.getInventory().setStorageContents(cloneArray(contents));
        }

        if (armor != null) {
            player.getInventory().setArmorContents(cloneArray(armor));
        }

        if (offhand != null) {
            player.getInventory().setItemInOffHand(offhand.clone());
        }

        player.setLevel(level);
        player.setExp(experienceProgress);
        player.setTotalExperience(totalExperience);

        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        for (PotionEffect effect : effects) {
            player.addPotionEffect(effect);
        }
    }

    public void restoreBeforeFailedMatch(Player player) {
        restore(player);
        player.setMaxHealth(maxHealth);
        player.setHealth(Math.min(health, maxHealth));
        player.setFoodLevel(foodLevel);
        player.setSaturation(saturation);
        player.setExhaustion(exhaustion);
        player.setFireTicks(fireTicks);
        player.setGameMode(gameMode);
        player.setInvulnerable(invulnerable);
        player.setAllowFlight(allowFlight);
        if (allowFlight) {
            player.setFlying(flying);
        }
        if (!player.teleport(location)) {
            throw new IllegalStateException("Could not return player to their pre-match location.");
        }
    }

    private static ItemStack[] cloneArray(ItemStack[] source) {
        if (source == null) {
            return new ItemStack[0];
        }

        ItemStack[] cloned = new ItemStack[source.length];
        for (int i = 0; i < source.length; i++) {
            cloned[i] = source[i] != null ? source[i].clone() : null;
        }
        return cloned;
    }

    public ItemStack[] getContents() {
        return contents;
    }

    public ItemStack[] getArmor() {
        return armor;
    }

    public ItemStack getOffhand() {
        return offhand;
    }

    public List<PotionEffect> getEffects() {
        return effects;
    }
}
