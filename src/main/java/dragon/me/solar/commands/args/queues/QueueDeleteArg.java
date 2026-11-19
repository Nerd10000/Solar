package dragon.me.solar.commands.args.queues;

import dragon.me.solar.application.SolarContext;
import dragon.me.solar.configs.records.QueueRecord;
import dragon.me.solar.queue.InMemoryQueue;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

public class QueueDeleteArg {

    private SolarContext context;

    public QueueDeleteArg(SolarContext context) {
        this.context = context;
    }

    @Command("queue delete <name>")
    @Permission("solar.queue.delete")
    public void delete(CommandSourceStack stack, @Argument(value = "name", suggestions = "queue") String name) {

        if (!(stack.getSender() instanceof Player p)) {
            context.messageService.sendConsoleError(stack);
            return;
        }

        InMemoryQueue queue = context.queueManager.get(name);

        if (queue != null) {

            QueueRecord queueRecord =
                    context.configManager.queuesRecord().queues().get(queue.name);
            context.configManager.deleteQueue(queueRecord);
            context.queueManager.deleteQueue(queue);

            context.messageService.send(
                    p, context.messageService.language().queueDeleted(), Placeholder.parsed("queue", name));

        } else {

            context.messageService.send(p, context.messageService.language().queueNotExists());
            return;
        }
    }
}
