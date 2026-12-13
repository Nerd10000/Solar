package dragon.me.solar.kit;

import dragon.me.solar.api.flags.FlagRegistry;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.configs.records.KitRecord;
import dragon.me.solar.configs.records.KitsRecord;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

public class KitManager {

    private final Map<String, InMemoryKit> kits = new HashMap<>();
    private final FlagRegistry flagRegistry;

    public KitManager() {
        this(KitFlagKeys.createRegistry());
    }

    public KitManager(FlagRegistry flagRegistry) {
        this.flagRegistry = flagRegistry;
    }

    public void load(KitsRecord record) {

        Map<String, InMemoryKit> loaded = new HashMap<>();

        for (Map.Entry<String, KitRecord> entry : record.kits().entrySet()) {
            KitRecord kit = entry.getValue();
            loaded.put(
                    entry.getKey(),
                    new InMemoryKit(
                            kit.id(),
                            kit.items(),
                            kit.potionEffects(),
                            kit.armor(),
                            kit.offhand(),
                            kit.flags(),
                            flagRegistry));
        }

        kits.clear();
        kits.putAll(loaded);
    }

    public boolean create(InMemoryKit kit) {

        if (kits.containsKey(kit.kitId)) {
            return false;
        }

        kits.put(kit.kitId, kit);
        return true;
    }

    public @Nullable InMemoryKit getKit(String kitId) {

        return kits.get(kitId);
    }

    public void deleteKit(String kitId) {
        kits.remove(kitId);
    }

    public Map<String, InMemoryKit> getKits() {
        return Map.copyOf(kits);
    }

    public FlagRegistry getFlagRegistry() {
        return flagRegistry;
    }
}
