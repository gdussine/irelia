package irelia.data.account;

/** A Riot account (account-v1). */
public record Account(
        String puuid,
        String gameName,
        String tagLine) {

    /** {@code "gameName#tagLine"}. */
    public String riotId() {
        return gameName + "#" + tagLine;
    }

    @Override
    public String toString() {
        return riotId();
    }
}
