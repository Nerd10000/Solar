package dragon.me.solar.commands.args.party;

import dragon.me.solar.api.events.PartyCreateEvent;
import dragon.me.solar.party.InMemoryParty;
import dragon.me.solar.party.PartySnapshots;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Command;

public class PartyCreateArg {
    private final PartyCommandContext context;

    public PartyCreateArg(PartyCommandContext context) {
        this.context = context;
    }

    @Command("party create")
    public void create(CommandSourceStack stack) {
        if (!(stack.getSender() instanceof Player player)) {
            context.sendConsoleError(stack);
            return;
        }
        if (context.partyManager().isMemberOfAParty(player.getUniqueId())) {
            context.send(player, context.language().cantCreatePartyAsMemberOfAParty());
            return;
        }

        InMemoryParty party = new InMemoryParty(UUID.randomUUID(), player.getUniqueId());
        context.partyManager().addParty(party);
        Bukkit.getPluginManager().callEvent(new PartyCreateEvent(PartySnapshots.from(party)));
        context.send(player, context.language().partyCreated());
    }
}
