package dragon.me.solar.messages;

import dragon.me.solar.Solar;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.configs.records.LanguageRecord;
import dragon.me.solar.hooks.Compatibilities;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import java.util.stream.Stream;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

public class MessageService {
    private final ConfigManager configManager;
    private final MiniMessage miniMessage;

    public MessageService(ConfigManager configManager, MiniMessage miniMessage) {
        this.configManager = configManager;
        this.miniMessage = miniMessage;
    }

    private Component deserialize(String template, TagResolver... placeholders) {
        TagResolver prefix = Placeholder.parsed(
                "prefix",
                java.util.Objects.requireNonNullElse(
                        configManager.languageRecord().prefix(), ""));

        TagResolver[] resolvers =
                Stream.concat(Stream.of(prefix), Arrays.stream(placeholders)).toArray(TagResolver[]::new);

        return miniMessage.deserialize(java.util.Objects.requireNonNullElse(template, ""), resolvers);
    }

    public Component render(Player player, String template, TagResolver... placeholders) {
        if (template == null || template.isEmpty()) return Component.empty();
        if (player != null && Solar.context().compatibilityChecker.isCompatibleWith(Compatibilities.PAPI)) {
            template = PlaceholderAPI.setPlaceholders(player, template);
        }

        return deserialize(template, placeholders);
    }

    public void sendActionBar(Player player, String template, TagResolver... placeholders) {
        player.sendActionBar(render(player, template, placeholders));
    }

    public void sendTitle(Player player, String title, String subtitle, TagResolver... placeholders) {

        player.showTitle(Title.title(render(player, title, placeholders), render(player, subtitle, placeholders)));
    }

    public void sendTitle(
            Player player, String title, String subtitle, int x, int y, int z, TagResolver... placeholders) {

        player.showTitle(
                Title.title(render(player, title, placeholders), render(player, subtitle, placeholders), x, y, z));
    }

    public Component render(CommandSourceStack stack, String template, TagResolver... placeholders) {
        return deserialize(template, placeholders);
    }

    public void send(Player player, String template, TagResolver... placeholders) {
        player.sendMessage(render(player, template, placeholders));
    }

    public void send(CommandSourceStack stack, String template, TagResolver... placeholders) {
        stack.getSender().sendMessage(render(stack, template, placeholders));
    }

    public void sendConsoleError(CommandSourceStack stack) {
        send(stack, configManager.languageRecord().consoleCantRun());
    }

    public LanguageRecord language() {
        return configManager.languageRecord();
    }
}
