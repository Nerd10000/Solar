package dragon.me.solar.commands.args.duel;

import dragon.me.solar.Solar;
import dragon.me.solar.match.InMemoryMatch;
import dragon.me.solar.match.MatchManager;
import dragon.me.solar.match.MatchService;
import dragon.me.solar.match.player.PlayerSnapshot;
import dragon.me.solar.match.teams.InMemoryTeam;
import dragon.me.solar.match.utils.MatchEndReason;
import dragon.me.solar.match.utils.MatchStageEnum;
import dragon.me.solar.messages.MessageService;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;

public class FfCommand {

    private final MessageService messageService;
    private final MatchService matchService;
    private final MatchManager matchManager;

    public FfCommand(MessageService messageService, MatchService matchService, MatchManager matchManager) {
        this.messageService = messageService;
        this.matchService = matchService;
        this.matchManager = matchManager;
    }

    @Command("ff")
    @Command("leave")
    @Command("forfeit")
    public void forfeit(CommandSourceStack stack) {

        if (!(stack.getSender() instanceof Player p)) {

            messageService.sendConsoleError(stack);
            return;
        }

        if (!matchManager.isPlayerInAMatch(p.getUniqueId())) {

            messageService.send(p, messageService.language().playerNotInMatch());
            return;
        }

        InMemoryMatch match = matchManager.getMatchByMember(p.getUniqueId());

        if (match == null) {
            messageService.send(p, messageService.language().playerNotInMatch());
            return;
        }

        if (match.getStage() == MatchStageEnum.ENDED) return;

        p.teleport(Solar.context().configManager.getLobbyLocation());

        for (InMemoryTeam team : match.getTeamList()) {
            team.getMembers().removeIf(member -> member.uuid().equals(p.getUniqueId()));
        }

        List<InMemoryTeam> aliveTeams = match.getTeamList().stream()
                .filter(team -> !team.getMembers().isEmpty())
                .toList();

        boolean matchOver = aliveTeams.size() <= 1;
        InMemoryTeam winner = matchOver && !aliveTeams.isEmpty() ? aliveTeams.getFirst() : null;

        if (matchOver) {
            matchService.finishMatch(match, winner, MatchEndReason.FORFEIT);
        }

        match.broadcast(Solar.context()
                .miniMessage
                .deserialize(
                        messageService.language().playerForfeitedmatch(),
                        Placeholder.parsed("player", p.getName()),
                        Placeholder.parsed("prefix", messageService.language().prefix())));

        PlayerSnapshot snapshot = match.getSavedInventories().get(p.getUniqueId());

        if (snapshot != null) {

            p.getInventory().setContents(snapshot.getContents());
            p.getInventory().setArmorContents(snapshot.getArmor());
            p.getInventory().setItemInOffHand(snapshot.getOffhand());
            p.clearActivePotionEffects();

            p.updateInventory();
        }
    }
}
