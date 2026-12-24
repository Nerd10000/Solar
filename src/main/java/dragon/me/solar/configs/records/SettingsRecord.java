package dragon.me.solar.configs.records;

import java.util.ArrayList;
import java.util.List;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record SettingsRecord(
        @Setting("arena") GlobalArenaSettingsRecord arena,
        @Setting("duel-request-expire-time") long duelRequestExpireTime,
        @Setting("lobby-location") LobbyRecord lobbyRecord,
        @Setting("kiteditor-location") KitEditorLocationRecord kiteditorLocation,
        @Setting("sounds") SoundRecords soundRecords,
        @Setting("teleport-to-lobby-on-join") boolean teleportToLobbyOnJoin,
        @Setting("party-invite-expire-time") long partyInviteExpireTime,
        @Setting("rating-settings") RatingSettingsRecord ratingSettings,
        @Setting("whitelisted-match-commands") List<String> whitelistedMatchCommands,
        @Setting("use-namespaced-commands") boolean useNamespacedCommands,

        @Setting("vicotry-match-commands") List<String> victoryMatchCommands,
        @Setting("loser-match-commands") List<String> loserMatchCommands,
        @Setting("vicotry-round-commands") List<String> victoryRoundCommands,
        @Setting("loser-round-commands") List<String> loserRoundCommands,
        @Setting("database-configuration") DatabaseConfig databaseConfig,

        @Setting("round-delay") int roundDelay,

        @Setting("enable-better-replay-support") boolean enableBetterReplaySupport) {

    public SettingsRecord {
        if (databaseConfig == null) {
            databaseConfig = DatabaseConfig.DEFAULTS;
        }
    }

    public static final SettingsRecord DEFAULTS = new SettingsRecord(
            GlobalArenaSettingsRecord.DEFAULTS,
            120000,
            new LobbyRecord(0, 0, 0, 0f, 0f, "world"),
            new KitEditorLocationRecord(0, 0, 0, 0f, 0f, "world"),
            new SoundRecords(
                    "block.note.block.pling",
                    "block.beacon.activate",
                    "block.beacon.deactivate",
                    "entity.blaze.death",
                    "ui.toast.challange.complete",
                    "block.note_block.bass",
                    "entity.player.levelup",
                    "entity.wither.death"),
            true,
            120000,
            RatingSettingsRecord.DEFAULT,
            new ArrayList<>(List.of("^/queue(?:\\s+.*)?$", "^/duel(?:\\s+.*)?$", "^/party(?:\\s+.*)?$")),
            false,
            new ArrayList<>(List.of()),
            new ArrayList<>(List.of()),
            new ArrayList<>(List.of()),
            new ArrayList<>(List.of()),
            DatabaseConfig.DEFAULTS,
            2,
            true);

    public SettingsRecord updateLobbyLocation(LobbyRecord record) {

        SettingsRecord prev = new SettingsRecord(
                this.arena,
                this.duelRequestExpireTime,
                record,
                this.kiteditorLocation,
                this.soundRecords,
                this.teleportToLobbyOnJoin,
                this.partyInviteExpireTime,
                this.ratingSettings,
                this.whitelistedMatchCommands,
                this.useNamespacedCommands,
                this.victoryMatchCommands,
                this.loserMatchCommands,
                this.victoryRoundCommands,
                this.loserRoundCommands,
                this.databaseConfig,
                this.roundDelay,
                this.enableBetterReplaySupport);

        return prev;
    }

    public SettingsRecord updateKitEditorLocation(KitEditorLocationRecord record) {

        SettingsRecord prev = new SettingsRecord(
                this.arena,
                this.duelRequestExpireTime,
                this.lobbyRecord,
                record,
                this.soundRecords,
                this.teleportToLobbyOnJoin,
                this.partyInviteExpireTime,
                this.ratingSettings,
                this.whitelistedMatchCommands,
                this.useNamespacedCommands,
                this.victoryMatchCommands,
                this.loserMatchCommands,
                this.victoryRoundCommands,
                this.loserRoundCommands,
                this.databaseConfig,
                this.roundDelay,
                this.enableBetterReplaySupport);

        return prev;
    }
}
