package dragon.me.solar.hooks.skript;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.ClassInfo;
import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.registrations.Classes;
import dragon.me.solar.api.events.MatchEndEvent;
import dragon.me.solar.api.team.Team;
import dragon.me.solar.hooks.skript.expr.ExprPlayerTeam;
import dragon.me.solar.hooks.skript.expr.ExprWinnerTeam;
import dragon.me.solar.hooks.skript.expr.ExprWinnerTeamPlayers;
import dragon.me.solar.hooks.skript.props.CondTeamAlive;
import io.github.khstov.stringveil.annotations.Obfuscate;
import org.bukkit.entity.Player;
import org.skriptlang.skript.addon.SkriptAddon;
import org.skriptlang.skript.bukkit.registration.BukkitSyntaxInfos;
import org.skriptlang.skript.registration.DefaultSyntaxInfos;
import org.skriptlang.skript.registration.SyntaxRegistry;

@Obfuscate
public class SolarAddon {

    public static void register() {

        SkriptAddon addon = Skript.instance().registerAddon(SolarAddon.class, "SolarSkriptImpl");

        addon.syntaxRegistry()
                .register(
                        BukkitSyntaxInfos.Event.KEY,
                        BukkitSyntaxInfos.Event.builder(EvtMatchEnd.class, "Solar match end event")
                                .addPattern("solar match end")
                                .addEvent(MatchEndEvent.class)
                                .build());

        addon.syntaxRegistry()
                .register(
                        SyntaxRegistry.EXPRESSION,
                        DefaultSyntaxInfos.Expression.builder(ExprWinnerTeamPlayers.class, Player.class)
                                .addPattern("players of the winning team")
                                .supplier(ExprWinnerTeamPlayers::new)
                                .build());

        addon.syntaxRegistry()
                .register(
                        SyntaxRegistry.EXPRESSION,
                        DefaultSyntaxInfos.Expression.builder(ExprWinnerTeam.class, Team.class)
                                .addPattern("winning team of [the] match")
                                .supplier(ExprWinnerTeam::new)
                                .build());

        addon.syntaxRegistry()
                .register(
                        SyntaxRegistry.EXPRESSION,
                        DefaultSyntaxInfos.Expression.builder(ExprPlayerTeam.class, Team.class)
                                .addPattern("team where %player%")
                                .supplier(ExprPlayerTeam::new)
                                .build());

        Classes.registerClass(new ClassInfo<>(Team.class, "team"));

        // is team alive
        addon.syntaxRegistry()
                .register(
                        SyntaxRegistry.CONDITION,
                        PropertyCondition.infoBuilder(
                                        CondTeamAlive.class, PropertyCondition.PropertyType.BE, "alive", "team")
                                .build());
    }
}
