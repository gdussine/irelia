package irelia.tools;

import java.util.Locale;

import irelia.core.ApiKey;
import irelia.core.Irelia;
import irelia.core.Platform;
import irelia.data.account.Account;

/**
 * Development entry point ({@code gradle run}). The key comes from the
 * RIOT_API_KEY environment variable or from secrets.properties.
 */
public class Launcher {

	public static void main(String[] args) {
		try (Irelia irelia = Irelia.builder(ApiKey.load()).platform(Platform.EUW1).locale(Locale.US).build()
				.start()) {
			// new IreliaEnumBuilder(irelia).buildChampions();
			Account acc = irelia.account().byRiotId("Guillaume#TOP").join();
			System.out.println(acc);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
