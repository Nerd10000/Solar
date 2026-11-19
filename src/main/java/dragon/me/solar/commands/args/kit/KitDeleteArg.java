package dragon.me.solar.commands.args.kit;

import dragon.me.solar.application.SolarContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

public class KitDeleteArg {

    private SolarContext context;

    public KitDeleteArg(SolarContext context) {
        this.context = context;
    }

    @Command("kit delete <name>")
    @Permission("solar.kit.manage.delete")
    public void delete(CommandSourceStack stack, @Argument(value = "name", suggestions = "kits") String name) {

        if (!(stack.getSender() instanceof Player p)) {
            context.messageService.sendConsoleError(stack);
            return;
        }

        dragon.me.solar.kit.InMemoryKit inMemoryKit = context.kitManager.getKit(name);

        if (inMemoryKit != null) {

            dragon.me.solar.configs.records.KitRecord kitRecord =
                    context.configManager.kitsRecord().kits().get(name);
            context.configManager.deleteKit(kitRecord);
            context.kitManager.deleteKit(inMemoryKit.kitId);

            context.messageService.send(
                    p, context.messageService.language().kitDeleted(), Placeholder.parsed("kit", name));

        } else {

            context.messageService.send(p, context.messageService.language().kitNotFound());
            return;
        }
    }
}
