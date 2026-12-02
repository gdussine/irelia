package irelia.data.match;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Feats(
        @JsonProperty("EPIC_MONSTER_KILL") Feat epicMonsterKill,
        @JsonProperty("FIRST_BLOOD") Feat firstBlood,
        @JsonProperty("FIRST_TURRET") Feat firstTurret) {
}
