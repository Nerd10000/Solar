package dragon.me.solar.listeners;

import dragon.me.solar.Solar;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.messages.MessageService;
import io.github.khstov.stringveil.annotations.Obfuscate;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

@Obfuscate
public class PlayerCommandSendEventListener implements Listener {

    private final ConfigManager configManager;
    private final MessageService messageService;

    public PlayerCommandSendEventListener(ConfigManager configManager, MessageService messageService) {
        this.configManager = configManager;
        this.messageService = messageService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();

        boolean inDuel = Solar.matchManager.isPlayerInAMatch(uuid);
        boolean isEditing = Solar.kitService.getEditingSessions().containsKey(uuid);

        if (!inDuel && !isEditing) {
            return;
        }

        String command = event.getMessage();

        for (String regex : configManager.settingsRecord().whitelistedMatchCommands()) {
            Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(command);

            if (matcher.matches()) {
                event.setCancelled(true);

                messageService.send(
                        event.getPlayer(),
                        messageService.language().blockedCommands(),
                        Placeholder.parsed("command", command));

                return;
            }
        }
    }
}
