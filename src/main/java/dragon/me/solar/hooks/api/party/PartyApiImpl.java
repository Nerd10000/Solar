package dragon.me.solar.hooks.api.party;

import dragon.me.solar.api.party.Party;
import dragon.me.solar.api.party.PartyAPI;
import dragon.me.solar.hooks.api.ApiThreadGuard;
import dragon.me.solar.party.PartyManager;
import dragon.me.solar.party.PartySnapshots;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class PartyApiImpl implements PartyAPI {

    private final PartyManager partyManager;

    public PartyApiImpl(PartyManager partyManager) {
        this.partyManager = partyManager;
    }

    @Override
    public Optional<Party> getPartyByMember(UUID playerId) {
        ApiThreadGuard.requireServerThread("Party lookup");
        return Optional.ofNullable(partyManager.getPartyByMember(playerId)).map(this::snapshot);
    }

    @Override
    public List<Party> getParties() {
        ApiThreadGuard.requireServerThread("Party lookup");
        return partyManager.getParties().stream().map(this::snapshot).toList();
    }

    private Party snapshot(dragon.me.solar.party.InMemoryParty party) {
        return PartySnapshots.from(party);
    }
}
