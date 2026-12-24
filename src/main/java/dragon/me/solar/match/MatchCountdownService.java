package dragon.me.solar.match;

import dragon.me.solar.Solar;
import dragon.me.solar.api.kit.KitFlagKeys;
import dragon.me.solar.configs.ConfigManager;
import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.utils.MatchStageEnum;
import dragon.me.solar.messages.MessageService;
import dragon.me.solar.utils.SoundUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MatchCountdownService {

    private final Solar plugin;
    private final ConfigManager configManager;
    private final MessageService messages;

    public MatchCountdownService(final Solar plugin, final ConfigManager configManager, final MessageService messages) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.messages = messages;
    }

    public void start(final InMemoryMatch match) {
        final int seconds =
                Solar.context().kitManager.getKit(match.getKit()).flags.get(KitFlagKeys.COUNTDOWN);

        final String countdownSound =
                configManager.settingsRecord().soundRecords().countdownSound();

        final String startSound = configManager.settingsRecord().soundRecords().startSound();

        for (int i = 0; i < seconds; i++) {
            final int secondsLeft = seconds - i;

            Bukkit.getScheduler()
                    .runTaskLater(
                            plugin,
                            () -> {
                                if (match.getStage() != MatchStageEnum.STARTING) {
                                    return;
                                }

                                for (final TeamPlayer teamPlayer : match.getMembers()) {
                                    final Player player = Bukkit.getPlayer(teamPlayer.uuid());

                                    if (player == null) {
                                        continue;
                                    }

                                    SoundUtils.playConfiguredSound(
                                            player, countdownSound, Sound.BLOCK_NOTE_BLOCK_PLING);

                                    messages.send(
                                            player,
                                            messages.language().matchStartingMessage(),
                                            Placeholder.parsed("count", String.valueOf(secondsLeft)));

                                    messages.sendTitle(
                                            player,
                                            messages.language().countdownTitle(),
                                            messages.language().countdownSubtitle(),
                                            Placeholder.parsed("count", String.valueOf(secondsLeft)));
                                }
                            },
                            i * 20L);
        }

        Bukkit.getScheduler()
                .runTaskLater(
                        plugin,
                        () -> {
                            if (match.getStage() != MatchStageEnum.STARTING) {
                                return;
                            }

                            match.setStage(MatchStageEnum.ONGOING);
                            Solar.context().gateService.open(match);

                            for (final TeamPlayer teamPlayer : match.getMembers()) {
                                final Player player = Bukkit.getPlayer(teamPlayer.uuid());

                                if (player == null) {
                                    continue;
                                }

                                messages.sendTitle(
                                        player,
                                        messages.language().countdownEndTitle(),
                                        messages.language().countdownEndSubtitle(),
                                        0,
                                        20,
                                        5);

                                SoundUtils.playConfiguredSound(player, startSound, Sound.BLOCK_BEACON_ACTIVATE);

                                messages.send(player, messages.language().matchBegin());
                            }
                        },
                        seconds * 20L);
    }
}
