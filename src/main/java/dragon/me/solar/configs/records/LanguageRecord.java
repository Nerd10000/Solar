package dragon.me.solar.configs.records;

import java.util.List;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record LanguageRecord(
        @Setting("prefix") String prefix,
        @Setting("console-cant-run") String consoleCantRun,
        @Setting("ping-command") String pingCommand,
        @Setting("ping-other-command") String pingOtherCommand,
        @Setting("missing-dependency") String missingDependency,

        // Arena management
        @Setting("arena-already-exists") String arenaAlreadyExists,
        @Setting("arena-created") String arenaCreated,
        @Setting("arena-not-found") String arenaNotFound,
        @Setting("arena-edge-set") String arenaEdgeSet,
        @Setting("arena-spawn-set") String arenaSpawnSet,
        @Setting("arena-cant-be-finalized") String arenaCantBeFinalized,
        @Setting("arena-finalized") String arenaFinalized,
        @Setting("arena-schem-saved") String arenaSchemSaved,
        @Setting("arena-schem-error") String arenaSchemError,

        @Setting("arena-center-set") String arenaCenterSet,

        // Kit management
        @Setting("kit-created") String kitCreated,
        @Setting("kit-exists") String kitExists,
        @Setting("kit-not-found") String kitNotFound,
        @Setting("kit-items-set") String kitItemsSet,
        @Setting("kit-effects-set") String kitEffectsSet,
        @Setting("kit-flags-set") String kitFlagsSet,
        @Setting("kit-finalized") String kitFinalized,

        // Duel related messages
        @Setting("duel-request-expired") String duelRequestExpired,
        @Setting("duel-request-sent") String duelRequestSent,
        @Setting("duel-request-received") String duelRequestReceived,
        @Setting("too-many-duel-invites") String tooManyDuelInvites,
        @Setting("match-begin") String matchBegin,
        @Setting("duel-declined") String duelDeclined,
        @Setting("duel-declined-requester") String duelDeclinedRequester,
        @Setting("spectator-joined") String spectatorJoined,
        @Setting("spectator-left") String spectatorLeft,
        @Setting("match-not-found") String matchNotFound,
        @Setting("already-in-spectator") String alreadyInSpectator,
        @Setting("not-in-spectator") String notInSpectator,

        // Match related messages
        @Setting("player-died-to-player") String playerDiedToPlayer,
        @Setting("player-died-to-unknown-causes") String playerDiedToUnknownCauses,
        @Setting("match-won") String matchWon,
        @Setting("match-lost") String matchLost,
        @Setting("match-forfeit-win") String matchForfeitWin,
        @Setting("match-forfeit-loss") String matchForfeitLoss,
        @Setting("lobby-set") String lobbySet,

        // Maintenance related
        @Setting("maintenance-changed") String maintenanceChanged,
        @Setting("maintenance-prevention") String maintenancePrevention,

        // Party management
        @Setting("cant-create-party-as-member-of-a-party") String cantCreatePartyAsMemberOfAParty,
        @Setting("party-created") String partyCreated,
        @Setting("cant-do-party-as-member-only") String cantDoPartyAsMemberOnly,
        @Setting("party-disbanded") String partyDisbanded,
        @Setting("not-in-party") String notInParty,
        @Setting("player-joined-party") String playerJoinedParty,
        @Setting("party-invite-sent") String partyInviteSent,
        @Setting("party-invite-received") String partyInviteReceived,
        @Setting("not-invite-from-party") String notInviteFromParty,
        @Setting("player-left-party") String playerLeftParty,
        @Setting("no-such-party") String noSuchParty,
        @Setting("party-full") String partyFull,
        @Setting("not-party-leader") String notPartyLeader,
        @Setting("invalid-event-type") String invalidEventType,
        @Setting("party-owner-left") String partyOwnerLeft,
        @Setting("party-transfer") String partyTransfer,
        @Setting("party-invite-denied") String partyInviteDenied,
        @Setting("party-info") List<String> partyInfo,
        @Setting("party-kick-player") String partyKickPlayer,
        @Setting("party-broadcast") String partyBroadcast,
        @Setting("not-enough-players") String notEnoughPlayers,

        // Queue related
        @Setting("queue-exists") String queueExists,
        @Setting("queue-created") String queueCreated,
        @Setting("queue-not-exists") String queueNotExists,
        @Setting("queue-flags-set") String queueFlagsSet,
        @Setting("joined-queue") String joinedQueue,
        @Setting("in-queue-actionbar") String inQueueActionbar,
        @Setting("not-in-queue") String notInQueue,
        @Setting("left-queue") String leftQueue,
        @Setting("toggle-queue") String toggleQueue,

        // Help messages
        @Setting("party-help") List<String> partyHelp,
        @Setting("arenas-help") List<String> arenasHelp,
        @Setting("solar-help") List<String> solarHelp,
        @Setting("queue-help") List<String> queueHelp,
        @Setting("elo-change") String eloChange,

        // Titles / Misc
        @Setting("match-found") String matchFound,
        @Setting("match-found-subtitle") String matchFoundSubtitle,

        @Setting("match-terminated-title") String matchTerminatedTitle,
        @Setting("match-terminated-subtitle") String matchTerminatedSubtitle,
        @Setting("kit-editor-set") String kitEditorSet,
        @Setting("player-not-editing-kit") String playerNotEditingKit,
        @Setting("player-already-editing-kits") String playerAlreadyEditingKits,
        @Setting("player-editing-different-kit") String playerEditingDifferentKit,
        @Setting("can-t-start-match-due-to-conflict") String canTStartMatchDueToConflict,
        @Setting("blocked-commands") String blockedCommands,

        @Setting("duel-self-error") String duelSelfError,
        @Setting("player-not-editing-any-kit") String playerNotEditingAnyKit,
        @Setting("gained-elo") String gainedElo,
        @Setting("lost-elo") String lostElo,
        @Setting("match-starting-message") String matchStartingMessage,
        @Setting("queue-time-format") String queueTimeFormat,
        @Setting("not-enough-elo-for-queue") String notEnoughEloForQueue,
        @Setting("match-start-failed") String matchStartFailed,
        @Setting("arena-deleted") String arenaDeleted,
        @Setting("kit-deleted") String kitDeleted,
        @Setting("queue-deleted") String queueDeleted,

        @Setting("player-not-in-match") String playerNotInMatch,
        @Setting("player-left-match") String playerLeftMatch,
        @Setting("player-forfeited-match") String playerForfeitedmatch,

        @Setting("countdown-title") String countdownTitle,
        @Setting("countdown-subtitle") String countdownSubtitle,

        @Setting("countdown-end-title") String countdownEndTitle,
        @Setting("countdown-end-subtitle") String countdownEndSubtitle) {

    public LanguageRecord {
        if (countdownTitle == null) countdownTitle = "<color:#FCD05C><count></color>";
        if (countdownSubtitle == null) countdownSubtitle = "<gray>Prepare for the fight!</gray>";
        if (countdownEndTitle == null) countdownEndTitle = "<color:#FCD05C>GO!</color>";
        if (countdownEndSubtitle == null) countdownEndSubtitle = "<gray>Let the fight begin!</gray>";
        if (prefix == null) prefix = "";
    }

    public static final LanguageRecord DEFAULTS = new LanguageRecord(
            "<i><b><gradient:#FCD05C:#A48022>Solar</gradient></b></i> <grey>→<reset> ",
            "<prefix><red>This command can only be executed in-game!",
            "<grey>Your ping is <color:#FCD05C><ping></color> ms.</grey>",
            "<color:#FCD05C><target></color><grey>'s ping is" + " <color:#FCD05C><ping></color> ms.</grey>",
            "<prefix><red>Hey! We have detected that the server does not have"
                    + " <bold><dependency></bold> installed! Please install it and restart the"
                    + " server!</red>",
            "<prefix><red>The arena already exists!</red>",
            "<prefix><gray>The arena named <color:#FCD05C><arena></color> was" + " created.</gray>",
            "<prefix><red>Arena not found!</red>",
            "<prefix><gray>You have set arena edge #<edge> of"
                    + " the arena named <color:#FCD05C><arena></color>.</gray>",
            "<prefix><gray>You have set arena spawn #<spawn>"
                    + " of the arena named <color:#FCD05C><arena></color>.</gray>",
            "<prefix><red>Hey! You can't finalize the arena setup because it is incomplete."
                    + " </red><gray>Make sure you have set the <color:#FCD05C>edges and spawn"
                    + " points</color>!</gray>",
            "<prefix><gray>The arena has been <color:#FCD05C>finalized</color>! Now"
                    + " please add kits to this arena using the"
                    + " <color:#FCD05C>/kit</color> command</gray>!",
            "<prefix><gray>The arena schematic has been saved to"
                    + " <color:#FCD05C>Solar/schems/<name>.schem</color>!</gray>",
            "<prefix><red>Saving the schematic failed due to a critical error."
                    + " Check the console for more details!</red>",
            "<prefix><gray>The <color:#FCD05C>center</color> location has been set.</gray>",
            "<prefix><gray>You have created kit <color:#FCD05C>'<kit>'</color>!</gray>",
            "<prefix><red>Kit '<kit>' already exists!</red>",
            "<prefix><red>Kit '<kit>' does not exist!</red>",
            "<prefix><gray>The items for <color:#FCD05C>'<kit>'</color> have been" + " set!</gray>",
            "<prefix><gray>The potion effects for <color:#FCD05C>'<kit>'</color> have been" + " set!</gray>",
            "<prefix><gray>The flags for <color:#FCD05C>'<kit>'</color> have been set.</gray> ",
            "<prefix><gray>Kit <color:#FCD05C>'<kit>'</color> has been" + " finalized!</gray>",
            "<prefix><gray>The duel invite sent to <color:#FCD05C><player></color> has"
                    + " <color:#FCD05C>expired</color>!</gray>",
            "<prefix><gray>The <color:#FCD05C>FT<rounds></color>"
                    + " <color:#FCD05C><kit></color> duel invite to"
                    + " <color:#FCD05C><player></color> has been sent!</gray>",
            "<prefix><gray><color:#FCD05C><player></color> sent you a"
                    + " <color:#FCD05C>FT<rounds> <kit></color> duel request! Click"
                    + " here to <click:run_command:'duel accept"
                    + " <player>'><green><b><u>ACCEPT</u></b></green></click> or"
                    + " <click:run_command:'duel decline"
                    + " <player>'><red><b><u>DECLINE</u></b></red></click>.</gray>",
            "<prefix><red>You can only have one pending duel request at a time. Please wait"
                    + " until it is accepted or declined!</red>",
            "<prefix><#FCD05C>The match will begin shortly!</#FCD05C>",
            "<prefix><gray>You have declined <color:#fcd05c><sender></color>'s" + " duel request!</gray>",
            "<prefix><gray><color:#fcd05c><target></color> has declined your duel request!</gray>",
            "<prefix><gray><color:#fcd05c><spectator></color> is now" + " spectating!</gray>",
            "<prefix><gray><color:#fcd05c><spectator></color> is no longer spectating!</gray>",
            "<prefix><red>Match not found!</red>",
            "<prefix><red>You are already spectating! Please leave first.</red>",
            "<prefix><red>You need to be in spectator mode in order to leave!</red>",
            "<prefix><color:#fcd05c>☠ <victim></color> was killed by <color:#fcd05c><killer></color>!",
            "<gray><color:#fcd05c>☠ <victim></color> died in" + " <color:#fcd05c>combat</color>!</gray>",
            "<prefix><green>You won the duel!</green>",
            "<prefix><red>You lost the duel. Winner: <color:#FCD05C><winner></color></red>",
            "<prefix><green>You won by forfeit!</green>",
            "<prefix><red>You forfeited the duel. Winner:" + " <color:#FCD05C><winner></color></red>",
            "<prefix><gray>Lobby location has been set.</gray>",
            "<prefix><gray>Maintenance mode was changed to" + " <color:#fcd05c><status></color>!</gray>",
            "<prefix><red>You can't start a new match while maintenance mode is enabled."
                    + " Contact a staff member for more information!</red>",
            "<prefix><red>You can't create a party while you're already in one!</red>",
            "<prefix><gray>The <color:#fcd05c>party</color> has been" + " <color:#fcd05c>created</color>!</gray>",
            "<prefix><red>You can't <action> the party because you're not its leader!</red>",
            "<prefix><gray>The party has been <color:#fcd05c>disbanded</color> by"
                    + " <color:#fcd05c><owner></color>!</gray>",
            "<prefix><red>You are not in a party!</red>",
            "<prefix><color:#fcd05c><player></color> <gray>joined the" + " party!</gray>",
            "<prefix><color:#fcd05c><player></color> <gray>was invited to the" + " party!</gray>",
            "<prefix><gray>You have been invited to <color:#fcd05c><player>'s"
                    + " party</color></gray>! <click:run_command:'party accept"
                    + " <player>'><green><b><u>ACCEPT</u></b></green></click>"
                    + " <click:run_command:'party decline"
                    + " <player>'><red><b><u>DECLINE</u></b></red></click>",
            "<prefix><red>You don't have a pending invite from that party!</red>",
            "<prefix><gray><color:#fcd05c><player></color> left the party!</gray>",
            "<prefix><red>Party not found!</red>",
            "<prefix><red>The party is full!</red>",
            "<prefix><red>You are not the leader of the party!</red>",
            "<prefix><red>Invalid event type! Use 'splitfight' or 'ffa'.</red>",
            "<prefix><gray>The party was disbanded because its owner, <color:#fcd05c><player></color>, left the server!</gray>",
            "<prefix><gray>Party ownership has been transferred to <color:#fcd05c><player></color>.</gray>",
            "<prefix><gray><color:#fcd05c><player></color>'s party invite was declined!</gray>",
            List.of(
                    "",
                    "<b><u><gradient:#FCD05C:#A48022>Information about the party</u></b>",
                    "<color:#fcd05c>Owner: </color><gray><owner></gray>",
                    "<color:#fcd05c>Members: </color><gray><members></gray>"),
            "<prefix><gray><color:#fcd05c><player></color> was kicked by the party leader!</gray>",
            "<prefix><gray>Your message has been sent to the party.</gray>",
            "<prefix><red>You can't start a Split Fight because there aren't enough players. At least 2 players are required to start a party event!</red>",
            "<prefix><red>A queue with that name already exists!</red>",
            "<prefix><gray>The queue <color:#fcd05c>'<queue>'</color> was created successfully!</gray>",
            "<prefix><red>The specified queue '<queue>' does not exist!</red>",
            "<prefix><gray>The flags for queue <color:#fcd05c>'<queue>'</color> have been set!</gray>",
            "<prefix><gray>You've joined the <color:#fcd05c>'<queue>'</color> queue!</gray>",
            "<color:#fcd05c>Queue → </color><gray>You're in <queues> queue(s) for <time>!</gray>",
            "<prefix><red>You're not in a queue!</red>",
            "<prefix><gray>You've left the <queue> queue!</gray>",
            "<prefix><gray>You've set queue <color:#fcd05c>'<queue>'</color> to <color:#fcd05c><status></color>.</gray>",
            List.of(
                    "<b><gradient:#FCD05C:#A48022><u>Help for Parties:</u></gradient></b>",
                    "<gradient:#FCD05C:#A48022>/party create - Creates the party.</gradient>",
                    "<gradient:#FCD05C:#A48022>/party invite <player> - Invites the"
                            + " specified player to the party!</gradient>",
                    "<gradient:#FCD05C:#A48022>/party accept <player> - Accepts the" + " party invite.</gradient>",
                    "<gradient:#FCD05C:#A48022>/party disband - Disbands the party.</gradient>",
                    "<gradient:#FCD05C:#A48022>/party leave - Leaves the party.</gradient>",
                    "<gradient:#FCD05C:#A48022>/party start <kit> <type> - Starts the"
                            + " party with the specified kit and type (types: FFA, Split)"),
            List.of(
                    "<b><gradient:#FCD05C:#A48022><u>Help for Arenas:</u></gradient></b>",
                    "<gradient:#FCD05C:#A48022>/arenas create <name> - Creates an" + " arena named <arena>.</gradient>",
                    "<gradient:#FCD05C:#A48022>/arenas set-edge <arena> <1 | 2> - Sets"
                            + " the #1 or #2 corner of an arena.</gradient>",
                    "<gradient:#FCD05C:#A48022>/arenas set-spawn <arena> <1 | 2> -"
                            + " Sets the #1 or #2 team spawn for the arena.</gradient>",
                    "<gradient:#FCD05C:#A48022>/arenas set-center <arena> - Sets the FFA spawn.</gradient>",
                    "<gradient:#FCD05C:#A48022>/arenas finalize <arena> -"
                            + " Saves and finalizes the arena.</gradient>"),
            List.of(
                    "<b><gradient:#FCD05C:#A48022><u>Help for Solar:</u></gradient></b>",
                    "<gradient:#FCD05C:#A48022>/solar set-lobby - Sets the lobby location (where the players will be teleported after a match)",
                    "<gradient:#FCD05C:#A48022>/solar set-kit-editor - Sets the kit editor location.",
                    "<gradient:#FCD05C:#A48022>/solar reload - Reloads the configuration files.",
                    "<gradient:#FCD05C:#A48022>/solar maintenance - Turn on or off maintenance mode. (Players will not be able to start a new match!)"),
            List.of(
                    "<b><gradient:#FCD05C:#A48022><u>Help for Queue:</u></gradient></b>",
                    "<gradient:#FCD05C:#A48022>/queue create <name> <kit> - Creates a queue.</gradient>",
                    "<gradient:#FCD05C:#A48022>/queue set-flags <name> <flags...> - Sets the flags for the specified queue.</gradient>",
                    "<gradient:#FCD05C:#A48022>/queue finalize <name> - Saves and finalizes the specified queue.</gradient>"),
            "<prefix><gray>You <status> <color:#fcd05c><change></color> Elo, going from <color:#fcd05c><old></color> to <color:#fcd05c><new></color>.",
            "<b><gradient:#FCD05C:#A48022><u>MATCH FOUND!</u></gradient></b>",
            "<gray>We found a match for you, prepare to fight!</gray>",
            "<red><u><b>MATCH TERMINATED!</b></u></red>",
            "<gray>The match has been terminated due to cheating.</gray>",
            "<prefix><gray>The <color:#FCD05C>kit editor</color> location has been set.</gray>",
            "<prefix><red>You are not editing any kits!</red>",
            "<prefix><red>You can't edit kits while you're already editing one!</red>",
            "<prefix><red>You can't save a different kit while editing another kit.</red>",
            "<prefix><red>The match couldn't be started because one or more players are queued or editing a kit.</red>",
            "<prefix><red>You can't run <command> right now.</red>",
            "<prefix><red>You can't duel yourself!</red>",
            "<prefix><red>You are not editing any kits!</red>",
            "gained",
            "lost",
            "<gray>Match starts in <color:#FCD05C><count></color>...</gray>",
            "%mm %ss",
            "<prefix><red>You don't have any ELO to join this queue! Train more and comeback when you have <elo>!</red>",
            "<prefix><red>The match could not be started and no match result was recorded. Your inventory, XP, and player state should be unchanged; contact staff if anything is missing.</red>",
            "<prefix><gray><color:#FCD05C><arena></color:#FCD05C> has been deleted!</gray>",
            "<prefix><gray><color:#FCD05C><kit></color:#FCD05C> has been deleted!</gray>",
            "<prefix><gray><color:#FCD05C><queue></color:#FCD05C> has been deleted!</gray>",
            "<prefix><red>You are not in a match!</red>",
            "<prefix><color:#FCD05C><player></color:#FCD05C><gray> left the match!</gray>",
            "<prefix><color:#FCD05C><player></color:#FCD05C><gray> forfeited the match!</gray>",
            "<color:#FCD05C><count></color>",
            "<gray>Prepare for the fight! </gray>",
            "<color:#FCD05C>GO!</color>",
            "<gray>Let the fight begain!</gray>");
}
