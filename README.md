# IRELIA : Riot API Wrapper

Welcome to this little personal project! 👋

## 🧑‍💻 About Me

I'm a hobbyist developer who builds stuff for my friends and myself. I enjoy sharing what I make, so everything here is **public and reusable**. If it helps someone else along the way, that’s a win!

## 📦 About the Library

This is a **wrapper for the Riot Games API**, focused specifically on **League of Legends**. The goal is to make it easier to work with Riot’s data by wrapping API calls in a simpler, more developer-friendly interface.

## 🚀 Main Features

- Fetch summoner (player) info
- Get match stats
- Retrieve match history
- Access ranked data, leagues, and more
- Additional features coming soon!

## 🛠️ Usage

### Install

The library is published to the local Maven repository (`gradle publishToMavenLocal`), then:

```kotlin
repositories { mavenLocal() }
dependencies { implementation("io.gdussine:irelia:2.1.0") }
```

### Your API key

Get a key on the [Riot developer portal](https://developer.riotgames.com/), then either set the
`RIOT_API_KEY` environment variable, or put `apikey=RGAPI-...` in a `secrets.properties` file on the
classpath. `ApiKey.load()` reads it from there. Never commit it.

### First calls

```java
try (Irelia irelia = Irelia.builder(ApiKey.load())
        .platform(Platform.EUW1)
        .locale(Locale.FRANCE)
        .build()
        .start()) {                       // checks the key against the API

    Account account = irelia.account().byRiotId("Name#TAG").join();
    List<ChampionMastery> top = irelia.mastery().top(account.puuid(), 3).join();
    List<String> matchIds = irelia.match()
            .byPuuid(account.puuid(), new MatchQuery().withCount(10)).join();
}
```

Every method is asynchronous and returns a `CompletableFuture`: chain it (`thenApply`,
`thenCompose`...) or `join()` it. Requests are rate limited for you, following the limits Riot
sends back, and a `429` is retried.

### Errors

- A resource that does not exist (HTTP 404: unknown account, player not in game...) completes with `null`.
- Any other HTTP error fails the future with a `RiotResponseException`: `getCode()`, and
  `isRetryable()` tells a temporary failure (429, 5xx) from a definitive one.
- A network error, a timeout or a stopped instance fails it with an `IreliaException`.

```java
irelia.summoner().byPuuid(puuid).exceptionally(e -> {
    if (e.getCause() instanceof RiotResponseException riot && riot.isRetryable())
        retryLater(); // Riot is overloaded
    return null;
});
```

### Static data

Champions, items and profile icons come from Data Dragon, loaded once and cached:

```java
DDragon dragon = irelia.ddragon().getDDragon().join();
ChampionInfo info = dragon.champion(Champions.Irelia);
byte[] icon = irelia.ddragon().getChampionIcon(Champions.Irelia).join();
```

## 📚 Requirements

- A valid Riot API key  
- Java 21

## 🧪 Development

```
gradle build              # compile + unit tests, no key needed
gradle integrationTest    # tests against the live Riot API (needs a key)
gradle generateEnums      # regenerate Champions / QueueTypes after a new patch
```

See [CHANGELOG.md](CHANGELOG.md) for the changes between versions.

## 📖 Documentation

I’m doing my best to document everything clearly. Don’t hesitate to browse the source code—it’s often where the real answers are 😄

## 🤝 Contributing

Want to improve something, fix a bug, or add a new feature? Go ahead and open a pull request!  
It’s open source, it’s fun, and it gets better when more people join in.

## 📄 License

This project is open and reusable. Use it however you like !

---

Thanks for stopping by!  
If you find this useful, give it a ⭐ or share it with a friend 👌
