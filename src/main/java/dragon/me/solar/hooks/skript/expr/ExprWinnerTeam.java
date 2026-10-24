package dragon.me.solar.hooks.skript.expr;

import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import dragon.me.solar.api.events.MatchEndEvent;
import dragon.me.solar.api.team.Team;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

public class ExprWinnerTeam extends SimpleExpression<Team> {
    @Override
    protected Team @Nullable [] get(Event event) {
        if (!(event instanceof MatchEndEvent)) {
            return new Team[0];
        }

        return new Team[] {((MatchEndEvent) event).getWinner()};
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public Class<? extends Team> getReturnType() {
        return Team.class;
    }

    @Override
    public String toString(@Nullable Event event, boolean debug) {
        return "winning team of match";
    }

    @Override
    public boolean init(
            Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
        return true;
    }
}
