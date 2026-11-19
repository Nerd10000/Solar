package dragon.me.solar.commands.args.arena;

import dragon.me.solar.application.SolarContext;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.configs.records.ArenaRecord;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

public class ArenaDeleteArg {

    private SolarContext context;

    public ArenaDeleteArg(SolarContext context) {
        this.context = context;
    }

    @Command("arenas delete <arena>")
    @Permission("solar.arena.manage.delete")
    public void delete(CommandSourceStack stack, @Argument(value = "arena", suggestions = "arenas") String arena) {

        if (!(stack.getSender() instanceof Player p)) {
            context.messageService.sendConsoleError(stack);
            return;
        }

        InMemoryArena inMemoryArena = context.arenaManager.getArena(arena);

        if (inMemoryArena != null) {

            ArenaRecord arenaRecord =
                    context.configManager.arenasRecord().arenas().get(arena);
            context.configManager.deleteArena(arenaRecord);
            context.arenaManager.deleteArena(inMemoryArena);

            context.messageService.send(
                    p, context.messageService.language().arenaDeleted(), Placeholder.parsed("arena", arena));

        } else {

            context.messageService.send(p, context.messageService.language().arenaNotFound());
            return;
        }
    }
}
