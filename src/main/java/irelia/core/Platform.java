package irelia.core;

/** Platform routing values of the Riot API, with the regional cluster of each one. */
public enum Platform {

	BR1(Region.AMERICAS), EUW1(Region.EUROPE), EUN1(Region.EUROPE), JP1(Region.ASIA), KR(Region.ASIA),
	LA1(Region.AMERICAS), LA2(Region.AMERICAS), ME1(Region.EUROPE), NA1(Region.AMERICAS), OC1(Region.SEA),
	TR1(Region.EUROPE), RU(Region.EUROPE), PH2(Region.SEA), SG2(Region.SEA), TH2(Region.SEA), TW2(Region.SEA),
	VN2(Region.SEA);

	private Region region;

	private Platform(Region region) {
		this.region = region;
	}

	/** The regional cluster of this platform, as used by match-v5 (e.g. {@code SEA} for OC1). */
	public Region getRegion() {
		return region;
	}

	/**
	 * The cluster to use for account-v1, which serves every account from {@code AMERICAS}, {@code ASIA} or
	 * {@code EUROPE} only: the nearest one ({@code ASIA} for the {@code SEA} platforms).
	 */
	public Region getAccountRegion() {
		return region == Region.SEA ? Region.ASIA : region;
	}

	public String getMatchId(long gameId){
		return "%s_%d".formatted(name(), gameId);
	}

}
