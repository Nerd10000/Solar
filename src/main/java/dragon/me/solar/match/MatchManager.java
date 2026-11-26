package dragon.me.solar.match;

import dragon.me.solar.Solar;
import dragon.me.solar.match.utils.MatchStageEnum;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

public class MatchManager {

    private final List<InMemoryMatch> matchList = new ArrayList<>();
    private final Map<UUID, UUID> startingMembers = new HashMap<>();

    public MatchManager() {}

    public List<InMemoryMatch> getMatchList() {
        return List.copyOf(matchList);
    }

    public void remove(UUID uuid) {
        matchList.removeIf(match -> match.getUuid().equals(uuid));
        startingMembers.entrySet().removeIf(entry -> entry.getValue().equals(uuid));
    }

    public void add(InMemoryMatch match) {
        matchList.add(match);
        releaseStartingMembers(match);
    }

    public boolean reserveStartingMembers(InMemoryMatch match) {
        List<UUID> members =
                match.getMembers().stream().map(member -> member.uuid()).toList();
        if (members.stream().distinct().count() != members.size()
                || members.stream().anyMatch(this::isPlayerInAMatch)) {
            return false;
        }

        members.forEach(member -> startingMembers.put(member, match.getUuid()));
        return true;
    }

    public void releaseStartingMembers(InMemoryMatch match) {
        startingMembers.entrySet().removeIf(entry -> entry.getValue().equals(match.getUuid()));
    }

    public @Nullable InMemoryMatch getMatchByMember(UUID uuid) {

        for (InMemoryMatch match : matchList) {
            if (match.getMembers().stream().anyMatch(member -> member.uuid().equals(uuid))) {
                return match;
            }
        }
        return null;
    }

    public boolean isPlayerInAMatch(UUID playerId) {
        if (startingMembers.containsKey(playerId)) {
            return true;
        }

        for (InMemoryMatch match : matchList) {

            if (match.getMembers().stream().anyMatch(m -> m.uuid().equals(playerId))) {
                return true;
            }
        }
        return false;
    }

    public boolean isSpectatingAlready(UUID playerId) {
        return matchList.stream().anyMatch(match -> match.getSpectatorList().contains(playerId));
    }

    public InMemoryMatch getMatchForViewer(UUID uuid) {

        InMemoryMatch match = Solar.context().matchManager.getMatchByMember(uuid);

        if (match != null) {
            return match;
        }

        return Solar.context().matchManager.getMatchList().stream()
                .filter(m -> m.getStage() != MatchStageEnum.ENDED)
                .filter(m -> m.getSpectatorList().contains(uuid))
                .findFirst()
                .orElse(null);
    }
}
