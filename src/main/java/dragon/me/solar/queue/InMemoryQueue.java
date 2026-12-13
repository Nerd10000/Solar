package dragon.me.solar.queue;

import dragon.me.solar.Solar;
import dragon.me.solar.configs.records.QueueFlagsRecord;
import dragon.me.solar.configs.records.QueueRecord;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.UUID;

public class InMemoryQueue {

    public String kitId;
    public Queue<UUID> queue = new ArrayDeque<>();

    public final String name;
    public QueueFlagsRecord flags;

    public boolean isEnabled = false;

    public InMemoryQueue(String name, String kitId) {
        this.name = name;
        this.kitId = kitId;
    }

    public void join(UUID uuid) {

        if (queue.contains(uuid)) return;
        queue.add(uuid);
    }

    public boolean inQueue(UUID uuid) {

        return queue.contains(uuid);
    }

    public void leave(UUID uuid) {
        queue.remove(uuid);
    }

    public void requeueAtFront(Collection<UUID> players) {
        ArrayDeque<UUID> restored = new ArrayDeque<>();
        for (UUID player : players) {
            if (!queue.contains(player) && !restored.contains(player)) {
                restored.offer(player);
            }
        }
        restored.addAll(queue);
        queue.clear();
        queue.addAll(restored);
    }

    public UUID[] getNextParticipants(int amount) {
        if (queue.size() < amount) {
            return new UUID[0];
        }

        UUID[] results = new UUID[amount];

        for (int i = 0; i < amount; i++) {
            results[i] = queue.poll();
        }

        return results;
    }

    public UUID[] getBestParticipants(int amount, int baseline) {

        if (queue.size() < amount) {
            return new UUID[0];
        }

        if (!Solar.context().configManager.settingsRecord().ratingSettings().enableSkillBasedMatchMaking()) {
            return getNextParticipants(amount);
        }

        List<Candinate> queueMembers = new ArrayList<>();

        queue.iterator().forEachRemaining(m -> {
            queueMembers.add(new Candinate(m, Math.abs(Solar.context().cache.getElo(m, this.name) - baseline)));
        });

        UUID[] best = new UUID[amount];
        Random random = new Random();

        for (int i = 0; i < amount; i++) {
            int minDelta =
                    queueMembers.stream().mapToInt(Candinate::difference).min().orElseThrow();

            List<Candinate> closest = queueMembers.stream()
                    .filter(c -> c.difference() == minDelta)
                    .toList();

            Candinate selected = closest.get(random.nextInt(closest.size()));

            best[i] = selected.player();

            queue.remove(selected.player());
            queueMembers.remove(selected);
        }

        return best;
    }

    public boolean isEnoughForNextMatch(int teamSize) {

        return queue.size() >= teamSize * 2;
    }

    public QueueRecord toRecord() {

        return new QueueRecord(name, kitId, isEnabled, flags);
    }

    public static record Candinate(UUID player, int difference) {}
}
