package irelia.api;

/**
 * Every API of the library, one accessor per endpoint group. See the {@link irelia.api package documentation}
 * for the completion rules shared by all the methods.
 */
public interface RiotAPI {

    public AccountAPI account();

    public SummonerAPI summoner();

    public ChampionAPI champion();

    public LeagueAPI league();

    public StatusAPI status();

    public MasteryAPI mastery();

    public SpectatorAPI spectator();

    public MatchAPI match();

    public DDragonAPI ddragon();

    public CommunityAPI community();

}
