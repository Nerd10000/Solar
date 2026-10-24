package dragon.me.solar.hooks.skript.props;

import ch.njol.skript.conditions.base.PropertyCondition;
import dragon.me.solar.api.team.Team;

public class CondTeamAlive extends PropertyCondition<Team> {

    @Override
    public boolean check(Team value) {
        return value.isAlive();
    }

    @Override
    protected String getPropertyName() {
        return "alive";
    }
}
