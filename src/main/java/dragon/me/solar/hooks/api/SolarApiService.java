package dragon.me.solar.hooks.api;

import dragon.me.solar.api.SolarAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.jetbrains.annotations.Nullable;

/** Owns Solar's registration of the public Bukkit service. */
public final class SolarApiService {

    private final Plugin owner;
    private @Nullable SolarAPI api;

    public SolarApiService(Plugin owner) {
        this.owner = owner;
    }

    public void register(SolarAPI api) {
        if (this.api != null) {
            throw new IllegalStateException("Solar API is already registered");
        }
        Bukkit.getServicesManager().register(SolarAPI.class, api, owner, ServicePriority.Normal);
        this.api = api;
    }

    public void unregister() {
        if (api == null) {
            return;
        }
        Bukkit.getServicesManager().unregister(SolarAPI.class, api);
        api = null;
    }

    public @Nullable SolarAPI api() {
        return api;
    }
}
