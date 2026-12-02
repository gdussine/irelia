package irelia.service;

import java.util.List;

import org.slf4j.Logger;

import irelia.api.RiotAPI;
import irelia.core.IreliaContext;
import irelia.core.IreliaException;
import irelia.core.IreliaLogger;
import irelia.service.impl.AccountService;
import irelia.service.impl.ChampionService;
import irelia.service.impl.CommunityService;
import irelia.service.impl.DDragonService;
import irelia.service.impl.LeagueService;
import irelia.service.impl.MasteryService;
import irelia.service.impl.MatchService;
import irelia.service.impl.SpectatorService;
import irelia.service.impl.StatusService;
import irelia.service.impl.SummonerService;

public class RiotServices implements RiotAPI {

    private final Logger log = IreliaLogger.SERVICE.logger(getClass());

    private final AccountService account;
    private final DDragonService ddragon;
    private final LeagueService league;
    private final SpectatorService spectator;
    private final SummonerService summoner;
    private final MatchService match;
    private final StatusService status;
    private final CommunityService community;
    private final ChampionService champion;
    private final MasteryService mastery;

    private final List<RiotService> all;

    public RiotServices(IreliaContext context) {
        this.account = new AccountService(context);
        this.ddragon = new DDragonService(context);
        this.league = new LeagueService(context);
        this.spectator = new SpectatorService(context);
        this.summoner = new SummonerService(context);
        this.match = new MatchService(context);
        this.status = new StatusService(context);
        this.community = new CommunityService(context);
        this.champion = new ChampionService(context);
        this.mastery = new MasteryService(context);
        this.all = List.of(account, ddragon, league, spectator, summoner, match, status, community, champion,
                mastery);
    }

    /** Starts every service; the first failure stops the startup. */
    public void start() throws IreliaException {
        for (RiotService service : all) {
            try {
                service.start();
            } catch (RuntimeException e) {
                throw IreliaException.failedStart(IreliaException.riotServiceFailedStart(service, e));
            }
        }
    }

    /** Stops every service, even if some of them fail. */
    public void stop() {
        for (RiotService service : all) {
            try {
                service.stop();
            } catch (RuntimeException e) {
                log.warn(e.getMessage(), IreliaException.riotServiceFailedStop(service, e));
            }
        }
    }

    @Override
    public AccountService account() {
        return account;
    }

    @Override
    public DDragonService ddragon() {
        return ddragon;
    }

    @Override
    public LeagueService league() {
        return league;
    }

    @Override
    public SpectatorService spectator() {
        return spectator;
    }

    @Override
    public SummonerService summoner() {
        return summoner;
    }

    @Override
    public MatchService match() {
        return match;
    }

    @Override
    public StatusService status() {
        return status;
    }

    @Override
    public CommunityService community() {
        return community;
    }

    @Override
    public ChampionService champion() {
        return champion;
    }

    @Override
    public MasteryService mastery() {
        return mastery;
    }

}
