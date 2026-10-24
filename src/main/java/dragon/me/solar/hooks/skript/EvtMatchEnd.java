package dragon.me.solar.hooks.skript;

import ch.njol.skript.lang.util.SimpleEvent;
import dragon.me.solar.api.events.MatchEndEvent;
import org.bukkit.event.Event;

public class EvtMatchEnd extends SimpleEvent {

    @Override
    public boolean check(Event event) {
        return event instanceof MatchEndEvent;
    }
}
