package dragon.me.solar.hooks.api.queue;

import dragon.me.solar.api.queue.QueueFlags;
import dragon.me.solar.configs.records.QueueFlagsRecord;

public class QueueFlagsImpl implements QueueFlags {

    private final QueueFlagsRecord record;

    public QueueFlagsImpl(QueueFlagsRecord record) {
        this.record = record;
    }

    @Override
    public String getWeight() {
        return record.weight();
    }

    @Override
    public int getTeamSize() {
        return record.teamSize();
    }

    @Override
    public boolean getPartiesAllowed() {
        return record.allowParties();
    }

    @Override
    public int getMinimumRating() {
        return record.minRating();
    }

    @Override
    public String getPermission() {
        return record.permission();
    }

    @Override
    public int getMinimumPartySize() {
        return record.minPartySize();
    }

    @Override
    public int getMaximumPartySize() {
        return record.maxPartySize();
    }
}
