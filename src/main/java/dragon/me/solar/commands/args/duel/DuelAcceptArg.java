package dragon.me.solar.commands.args.duel;

import dragon.me.solar.Solar;
import dragon.me.solar.arena.ArenaManager;
import dragon.me.solar.arena.GridManager;
import dragon.me.solar.duel.DuelInviteManager;
import dragon.me.solar.duel.record.DuelInviteRecord;
import dragon.me.solar.kit.InMemoryKit;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.MatchService;
import dragon.me.solar.match.player.TeamPlayer;
import dragon.me.solar.match.teams.InMemoryTeam;
import dragon.me.solar.messages.MessageService;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;

public class DuelAcceptArg {
    private final ArenaManager arenaManager;
    private final GridManager gridManager;
    private final DuelInviteManager duelInviteManager;
    private final MatchService matchService;
    private final MessageService messages;

    public DuelAcceptArg(
            ArenaManager arenaManager,
            GridManager gridManager,
            DuelInviteManager duelInviteManager,
            MatchService matchService,
            MessageService messages) {
        this.arenaManager = arenaManager;
        this.gridManager = gridManager;
        this.duelInviteManager = duelInviteManager;
        this.matchService = matchService;
        this.messages = messages;
    }

    @Command("duel accept <player>")
    public void accept(CommandSourceStack stack, @Argument("player") Player player) {
        if (!(stack.getSender() instanceof Player sender)) {
            messages.sendConsoleError(stack);
            return;
        }
        if (Solar.MAINTENANCE_MODE) {
            messages.send(sender, messages.language().maintenancePrevention());
            return;
        }

        DuelInviteRecord invite = duelInviteManager.getBySender(player.getUniqueId());
        if (invite == null || !invite.receiver().equals(sender.getUniqueId())) {
            return;
        }
        InMemoryKit kit = Solar.context().kitManager.getKit(invite.kit());

        if (kit == null) {
            Solar.instance()
                    .getLogger()
                    .warning("Could not start duel: kit '" + invite.kit() + "' is no longer available.");
            sendStartupFailure(sender, player);
            return;
        }

        String arenaName = arenaManager.resolveArenaName(invite.map(), kit);
        if (arenaName == null) {
            Solar.instance()
                    .getLogger()
                    .warning("Could not start duel: arena '"
                            + invite.map()
                            + "' is unavailable for kit '"
                            + invite.kit()
                            + "'.");
            sendStartupFailure(sender, player);
            return;
        }

        if (matchService.isPlayerInMatchOrStarting(sender.getUniqueId())
                || matchService.isPlayerInMatchOrStarting(player.getUniqueId())) {
            messages.send(sender, messages.language().canTStartMatchDueToConflict());
            return;
        }

        if (!duelInviteManager.removeBySender(player.getUniqueId())) {
            return;
        }

        InMemoryTeam team1 =
                new InMemoryTeam(new ArrayList<>(List.of(TeamPlayer.fromUuid(sender.getUniqueId()))), true);
        InMemoryTeam team2 =
                new InMemoryTeam(new ArrayList<>(List.of(TeamPlayer.fromUuid(player.getUniqueId()))), true);

        InMemoryMatch match = new InMemoryMatch(new ArrayList<>(List.of(team1, team2)), invite.kit());

        match.setArenaName(arenaName);
        match.setGridSlot(gridManager.allocate());
        match.setRounds(Math.max(1, invite.rounds()));

        matchService.startMatch(match, false, null, () -> {
            messages.send(player, messages.language().matchBegin());
            messages.send(sender, messages.language().matchBegin());
        });
    }

    private void sendStartupFailure(Player sender, Player requester) {
        messages.send(sender, messages.language().matchStartFailed());
        messages.send(requester, messages.language().matchStartFailed());
    }
}
