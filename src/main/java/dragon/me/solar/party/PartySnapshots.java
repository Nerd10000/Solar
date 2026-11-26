package dragon.me.solar.party;

import dragon.me.solar.api.party.Party;
import java.util.List;

public final class PartySnapshots {

    private PartySnapshots() {}

    public static Party from(InMemoryParty party) {
        return new Party(party.getUuid(), party.getOwner(), List.copyOf(party.getMemberList()), party.getMaxMembers());
    }
}
