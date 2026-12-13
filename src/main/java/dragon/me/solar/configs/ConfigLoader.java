package dragon.me.solar.configs;

import dragon.me.solar.configs.utils.ItemStackSerializer;
import dragon.me.solar.configs.utils.PotionEffectSerializer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public class ConfigLoader<T> {

    /** Number of spaces per nesting level in the written YAML. */
    private static final int YAML_INDENT = 4;

    private final Path path;
    private final Class<T> type;
    private final Logger logger;
    private final YamlConfigurationLoader loader;

    private CommentedConfigurationNode root;

    public ConfigLoader(Path path, Class<T> type, Logger logger) {
        this.path = path;
        this.type = type;
        this.logger = logger;

        TypeSerializerCollection serializers = TypeSerializerCollection.builder()
                .registerAll(TypeSerializerCollection.defaults())
                .register(ItemStack.class, new ItemStackSerializer())
                .register(PotionEffect.class, new PotionEffectSerializer())
                .build();

        this.loader = YamlConfigurationLoader.builder()
                .path(path)
                .indent(YAML_INDENT)
                .nodeStyle(NodeStyle.BLOCK)
                .defaultOptions(options -> options.serializers(serializers))
                .build();
    }

    public T load(T defaults) throws ConfigurateException {
        createParentDirectories();

        boolean newFile = Files.notExists(path);
        root = newFile ? loader.createNode() : loader.load();

        // Missing keys fall back to the config class's field initializers.
        T config = newFile ? defaults : root.get(type);
        if (config == null) {
            config = defaults;
        }

        // Writes newly added options back to the file.
        root.set(type, config);
        loader.save(root);

        return config;
    }

    public void save(T config) throws ConfigurateException {
        if (root == null) {
            throw new IllegalStateException("load() must be called before save(): " + path);
        }

        root.set(type, config);
        loader.save(root);

        logger.info("Saved config file: " + path.getFileName());
    }

    private void createParentDirectories() {
        Path parent = path.getParent();
        if (parent == null) {
            return;
        }

        try {
            Files.createDirectories(parent);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create configuration directory: " + parent, e);
        }
    }
}
