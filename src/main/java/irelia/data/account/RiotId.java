package irelia.data.account;

import java.util.Objects;

/**
 * A Riot ID to look an account up: {@code gameName#tagLine}. Validated on creation, so an invalid input fails
 * before any request is sent.
 *
 * @throws IllegalArgumentException if the gameName is not 3-16 characters long or the tagLine 3-5
 */
public record RiotId(String gameName, String tagLine) {

    public RiotId {
        Objects.requireNonNull(gameName, "gameName");
        Objects.requireNonNull(tagLine, "tagLine");
        if (gameName.length() < 3 || gameName.length() > 16)
            throw new IllegalArgumentException("The gameName must be 3–16 characters long: " + gameName);
        if (tagLine.length() < 3 || tagLine.length() > 5)
            throw new IllegalArgumentException("The tagLine must be 3–5 characters long: " + tagLine);
    }

    /**
     * @param riotId {@code "gameName#tagLine"}
     * @throws IllegalArgumentException if it has no single {@code '#'} or an invalid part
     */
    public static RiotId parse(String riotId) {
        Objects.requireNonNull(riotId, "riotId");
        String[] parts = riotId.split("#", -1);
        if (parts.length != 2)
            throw new IllegalArgumentException(
                    "The Riot Id must include one '#' to separate gameName and tagLine: " + riotId);
        return new RiotId(parts[0], parts[1]);
    }

    @Override
    public String toString() {
        return gameName + "#" + tagLine;
    }
}
