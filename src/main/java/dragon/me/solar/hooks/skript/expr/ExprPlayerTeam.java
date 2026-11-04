package dragon.me.solar.hooks.skript.expr;

import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import dragon.me.solar.Solar;
import dragon.me.solar.api.match.Match;
import dragon.me.solar.api.team.Team;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

public class ExprPlayerTeam extends SimpleExpression<Team> {

    private Expression<Player> player;

    @Override
    protected Team @Nullable [] get(Event event) {

        Player target = player.getSingle(event);

        if (target == null) {
            return new Team[0];
        }

        Optional<Match> match = Solar.solarAPI().getMatchAPI().getMatch(target.getUniqueId());

        if (match.isPresent()) {

            Team team = match.get().getTeams().stream()
                    .filter(team1 -> team1.getPlayers().stream()
                            .anyMatch(teamPlayer -> teamPlayer.getUUID().equals(target.getUniqueId())))
                    .findFirst()
                    .orElse(null);

            return new Team[] {team};
        } else {
            return new Team[0];
        }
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
        return "team where " + player.toString(event, debug);
    }

    @Override
    public boolean init(
            Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {

        player = (Expression<Player>) expressions[0];
        return true;
    }
}
