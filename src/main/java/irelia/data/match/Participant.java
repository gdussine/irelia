package irelia.data.match;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;

import irelia.data.account.Account;

public record Participant(
        int allInPings, // Yellow crossed swords.
        int assistMePings, // Green flag.
        int assists, // Number of assists.
        int baronKills, // Number of baron kills.
        int bountyLevel, // Current bounty level of the participant.
        int champExperience, // Champion experience gained.
        int champLevel, // Champion level.
        int championId, // Champion ID.
        String championName, // Name of the champion.
        int commandPings, // Blue generic ping (ALT+click).
        int championTransform, // Utilized for Kayn's transformations.
        int consumablesPurchased, // Number of consumables purchased.
        Challenges challenges, // Challenges related to the participant.
        int damageDealtToBuildings, // Damage dealt to buildings.
        int damageDealtToObjectives, // Damage dealt to objectives.
        int damageDealtToTurrets, // Damage dealt to turrets.
        int damageSelfMitigated, // Damage mitigated by the participant.
        int deaths, // Number of deaths.
        int detectorWardsPlaced, // Number of detector wards placed.
        int doubleKills, // Number of double kills.
        int dragonKills, // Number of dragon kills.
        boolean eligibleForProgression, // Indicates eligibility for progression.
        int enemyMissingPings, // Yellow questionmark.
        int enemyVisionPings, // Red eyeball.
        boolean firstBloodAssist, // Indicates if the participant assisted in first blood.
        boolean firstBloodKill, // Indicates if the participant scored first blood.
        boolean firstTowerAssist, // Indicates if the participant assisted in first tower kill.
        boolean firstTowerKill, // Indicates if the participant scored first tower kill.
        boolean gameEndedInEarlySurrender, // Indicates if the game ended in early surrender.
        boolean gameEndedInSurrender, // Indicates if the game ended in surrender.
        int holdPings, // Number of hold pings.
        int getBackPings, // Yellow circle with horizontal line.
        int goldEarned, // Amount of gold earned.
        int goldSpent, // Amount of gold spent.
        String individualPosition, // Best guess for position played by the participant.
        int inhibitorKills, // Number of inhibitor kills.
        int inhibitorTakedowns, // Number of inhibitor takedowns.
        int inhibitorsLost, // Number of inhibitors lost.
        int item0, // Item slot 0.
        int item1, // Item slot 1.
        int item2, // Item slot 2.
        int item3, // Item slot 3.
        int item4, // Item slot 4.
        int item5, // Item slot 5.
        int item6, // Item slot 6.
        int itemsPurchased, // Number of items purchased.
        int killingSprees, // Number of killing sprees.
        int kills, // Number of kills.
        String lane, // Lane played by the participant.
        int largestCriticalStrike, // Largest critical strike damage dealt.
        int largestKillingSpree, // Largest killing spree.
        int largestMultiKill, // Largest multi-kill achieved.
        int longestTimeSpentLiving, // Longest time spent living.
        int magicDamageDealt, // Magic damage dealt.
        int magicDamageDealtToChampions, // Magic damage dealt to champions.
        int magicDamageTaken, // Magic damage taken.
        Missions missions, // Missions related to the participant.
        int neutralMinionsKilled, // Number of neutral minions killed.
        int needVisionPings, // Green ward.
        int nexusKills, // Number of nexus kills.
        int nexusTakedowns, // Number of nexus takedowns.
        int nexusLost, // Number of nexuses lost.
        int objectivesStolen, // Number of objectives stolen.
        int objectivesStolenAssists, // Number of assists for objectives stolen.
        int onMyWayPings, // Blue arrow pointing at ground.
        int participantId, // Unique identifier for the participant.
        int pentaKills, // Number of pentakills.
        Perks perks, // Perks related to the participant.
        int physicalDamageDealt, // Physical damage dealt.
        int physicalDamageDealtToChampions, // Physical damage dealt to champions.
        int physicalDamageTaken, // Physical damage taken.
        int placement, // Placement of the participant.
        int playerAugment1, // Player augment 1.
        int playerAugment2, // Player augment 2.
        int playerAugment3, // Player augment 3.
        int playerAugment4, // Player augment 4.
        int playerSubteamId, // Player subteam ID.
        int pushPings, // Green minion.
        int profileIcon, // Profile icon ID.
        String puuid, // Player's unique ID.
        int quadraKills, // Number of quadra kills.
        String riotIdGameName, // Riot ID game name.
        String riotIdName, // Riot ID name.
        String riotIdTagline, // Riot ID tagline.
        String role, // Role played by the participant.
        int sightWardsBoughtInGame, // Number of sight wards bought in the game.
        int spell1Casts, // Number of casts for spell 1.
        int spell2Casts, // Number of casts for spell 2.
        int spell3Casts, // Number of casts for spell 3.
        int spell4Casts, // Number of casts for spell 4.
        int subteamPlacement, // Subteam placement of the participant.
        int summoner1Casts, // Number of casts for summoner spell 1.
        int summoner1Id, // ID for summoner spell 1.
        int summoner2Casts, // Number of casts for summoner spell 2.
        int summoner2Id, // ID for summoner spell 2.
        String summonerId, // Summoner ID.
        int summonerLevel, // Summoner level.
        String summonerName, // Summoner name.
        boolean teamEarlySurrendered, // Indicates if the team surrendered early.
        int teamId, // Team ID.
        String teamPosition, // Best guess for position played by the team.
        int timeCCingOthers, // Total time CCing other champions.
        int timePlayed, // Total time played.
        int totalAllyJungleMinionsKilled, // Total ally jungle minions killed.
        int totalDamageDealt, // Total damage dealt.
        int totalDamageDealtToChampions, // Total damage dealt to champions.
        int totalDamageShieldedOnTeammates, // Total damage shielded on teammates.
        int totalDamageTaken, // Total damage taken.
        int totalEnemyJungleMinionsKilled, // Total enemy jungle minions killed.
        int totalHeal, // Total healing done.
        int totalHealsOnTeammates, // Total heals applied to teammates.
        int totalMinionsKilled, // Total minions killed.
        int totalTimeCCDealt, // Total time CC dealt.
        int totalTimeSpentDead, // Total time spent dead.
        int totalUnitsHealed, // Total units healed.
        int tripleKills, // Number of triple kills.
        int trueDamageDealt, // True damage dealt.
        int trueDamageDealtToChampions, // True damage dealt to champions.
        int trueDamageTaken, // True damage taken.
        int turretKills, // Number of turret kills.
        int turretTakedowns, // Number of turret takedowns.
        int turretsLost, // Number of turrets lost.
        int unrealKills, // Number of unreal kills.
        int visionScore, // Vision score.
        int visionClearedPings, // Number of vision cleared pings.
        int visionWardsBoughtInGame, // Number of vision wards bought in the game.
        int wardsKilled, // Number of wards killed.
        int wardsPlaced, // Number of wards placed.
        boolean win, // Indicates if the participant won the game.
        int basicPings,
        int dangerPings,
        @JsonProperty("playerAugment6") int playerAugment6,
        @JsonProperty("playerAugment5") int playerAugment5,
        @JsonProperty("retreatPings") int retreatPings,
        @JsonProperty("PlayerScore0") int playerScore0,
        @JsonProperty("PlayerScore1") int playerScore1,
        @JsonProperty("PlayerScore2") int playerScore2,
        @JsonProperty("PlayerScore3") int playerScore3,
        @JsonProperty("PlayerScore4") int playerScore4,
        @JsonProperty("PlayerScore5") int playerScore5,
        @JsonProperty("PlayerScore6") int playerScore6,
        @JsonProperty("PlayerScore7") int playerScore7,
        @JsonProperty("PlayerScore8") int playerScore8,
        @JsonProperty("PlayerScore9") int playerScore9,
        @JsonProperty("PlayerScore10") int playerScore10,
        @JsonProperty("PlayerScore11") int playerScore11,
        @JsonAnySetter Map<String, Object> unknownProperties) {

    /** Fields Riot added after this model was written. */
    public Participant {
        unknownProperties = unknownProperties == null ? Map.of() : unknownProperties;
    }

    /** The Riot account of this participant. */
    public Account account() {
        return new Account(puuid, riotIdGameName, riotIdTagline);
    }
}
