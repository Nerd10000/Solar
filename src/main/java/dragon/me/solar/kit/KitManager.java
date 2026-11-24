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

        for (Map.Entry<String, KitRecord> e : record.kits().entrySet()) {

            kits.put(
                    e.getKey(),
                    new InMemoryKit(
                            e.getValue().id(),
                            e.getValue().items(),
                            e.getValue().potionEffects(),
                            e.getValue().armor(),
                            e.getValue().offhand(),
                            e.getValue().flags(),
                            flagRegistry));
        }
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
