package dragon.me.solar.commands.args.arena;

import dragon.me.solar.Solar;
import dragon.me.solar.arena.ArenaSpawn;
import dragon.me.solar.arena.InMemoryArena;
import dragon.me.solar.messages.MessageService;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

public class ArenaSetCenterArg {

    private final MessageService messageService;

    public ArenaSetCenterArg(MessageService messageService) {
        this.messageService = messageService;
    }

    @Permission("solar.arena.manage.set-center")
    @Command("arenas set-center <arena>")
    public void setCenter(
            CommandSourceStack stack, @Argument(value = "arena", suggestions = "arenas") String arenaName) {

        if (!(stack.getSender() instanceof Player p)) {
            messageService.sendConsoleError(stack);
            return;
        }

        InMemoryArena arena = Solar.context().arenaManager.getArena(arenaName);

        if (arena == null) {
            messageService.send(p, "arena-not-found");
            return;
        }

        arena.center = ArenaSpawn.fromAbsolute(p.getLocation(), arena.getPasteOrigin());

        messageService.send(p, messageService.language().arenaCenterSet());
    }
}
