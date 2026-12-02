package irelia.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.api.DDragonAPI;
import irelia.core.IreliaContext;
import irelia.data.ddragon.ChampionInfo;
import irelia.data.ddragon.Champions;
import irelia.data.ddragon.DDragon;
import irelia.data.ddragon.DDragonObject;
import irelia.data.ddragon.IconInfo;
import irelia.data.ddragon.ItemInfo;
import irelia.request.core.RiotRequest;
import irelia.service.RiotService;

public class DDragonService extends RiotService implements DDragonAPI {

	public DDragonService(IreliaContext context) {
		super(context);
	}

	private final static String CHAMPIONS_URI = "cdn/%s/data/%s/champion.json";
	private final static String ICONS_URI = "cdn/%s/data/%s/profileicon.json";
	private final static String ITEMS_URI = "cdn/%s/data/%s/item.json";
	private final static String ICON_URI = "cdn/%s/img/profileicon/%s";
	private final static String CHAMPION_ICON_URI = "cdn/%s/img/champion/%s";
	private final static String CHAMPION_SPASH_URI = "cdn/img/champion/splash/%s_%s.jpg";
	private final static String LANGUAGES_URI = "cdn/languages.json";
	private final static String VERSION_URI = "api/versions.json";

	private final static TypeReference<byte[]> IMAGE = new TypeReference<byte[]>() {
	};

	// The loading (or loaded) DDragon, shared by every caller. Cleared if the loading fails.
	private final AtomicReference<CompletableFuture<DDragon>> cache = new AtomicReference<>();

	/** Starts loading DDragon in background, without blocking the startup. */
	@Override
	public void start() {
		this.getDDragon().whenComplete((dragon, e) -> {
			if (e != null)
				this.log.warn("DDragon preloading failed: {}", e.getMessage());
			else
				this.log.debug("{} loaded DDragon version {}.", getName(), dragon.version());
		});
	}

	@Override
	public void clearCache() {
		cache.set(null);
	}

	/** @deprecated misspelled, use {@link #clearCache()}. */
	@Deprecated
	public void clearCahche() {
		clearCache();
	}

	/** The icon image; {@code null} if the icon is unknown to DDragon. */
	@Override
	public CompletableFuture<byte[]> getProfileIcon(Integer iconId) {
		return getDDragon().thenCompose(dragon -> {
			IconInfo icon = dragon.icon(iconId);
			if (icon == null)
				return CompletableFuture.completedFuture(null);
			return getData(this.createDDragonRequest(IMAGE, ICON_URI, dragon.version(), icon.image().full()));
		});
	}

	/** The champion square image; {@code null} if the champion is unknown to DDragon. */
	@Override
	public CompletableFuture<byte[]> getChampionIcon(Champions champion) {
		return getDDragon().thenCompose(dragon -> {
			ChampionInfo info = dragon.champion(champion);
			if (info == null)
				return CompletableFuture.completedFuture(null);
			return getData(this.createDDragonRequest(IMAGE, CHAMPION_ICON_URI, dragon.version(),
					info.image().full()));
		});
	}

	/** The skin splash art; {@code null} if the champion is unknown to DDragon. */
	@Override
	public CompletableFuture<byte[]> getChampionSplash(Champions champion, int skinId) {
		return getDDragon().thenCompose(dragon -> {
			ChampionInfo info = dragon.champion(champion);
			if (info == null)
				return CompletableFuture.completedFuture(null);
			return getData(this.createDDragonRequest(IMAGE, CHAMPION_SPASH_URI, info.id(), skinId));
		});
	}

	/** The DDragon data, loaded once and cached. Concurrent callers share the same loading. */
	@Override
	public CompletableFuture<DDragon> getDDragon() {
		CompletableFuture<DDragon> current = cache.get();
		if (current != null)
			return current;
		CompletableFuture<DDragon> created = new CompletableFuture<>();
		if (!cache.compareAndSet(null, created))
			return cache.get();
		loadDDragon().whenComplete((dragon, e) -> {
			if (e == null && dragon != null) {
				created.complete(dragon);
				return;
			}
			cache.compareAndSet(created, null); // let the next call try again
			created.completeExceptionally(e != null ? e : new IllegalStateException("DDragon not found"));
		});
		return created;
	}

	/** Language, then latest version, then the three data files of that version in parallel. */
	private CompletableFuture<DDragon> loadDDragon() {
		TypeReference<List<String>> typeList = new TypeReference<List<String>>() {
		};
		TypeReference<DDragonObject<ChampionInfo>> typeChampion = new TypeReference<DDragonObject<ChampionInfo>>() {
		};
		TypeReference<DDragonObject<IconInfo>> typeIcon = new TypeReference<DDragonObject<IconInfo>>() {
		};
		TypeReference<DDragonObject<ItemInfo>> typeItem = new TypeReference<DDragonObject<ItemInfo>>() {
		};
		CompletableFuture<String> lang = getRiotObject(this.createDDragonRequest(typeList, LANGUAGES_URI))
				.thenApply(list -> list.stream().filter(x -> x.contains(context.lang())).findAny().orElse("en_US"));
		return lang.thenCompose(language -> getRiotObject(this.createDDragonRequest(typeList, VERSION_URI))
				.thenCompose(versions -> {
					String version = versions.get(0);
					var champions = getRiotObject(this.createDDragonRequest(typeChampion, CHAMPIONS_URI, version, language));
					var icons = getRiotObject(this.createDDragonRequest(typeIcon, ICONS_URI, version, language));
					var items = getRiotObject(this.createDDragonRequest(typeItem, ITEMS_URI, version, language));
					return CompletableFuture.allOf(champions, icons, items).thenApply(done -> new DDragon(version,
							language, champions.join().data(), icons.join().data(), items.join().data()));
				}));
	}
}
