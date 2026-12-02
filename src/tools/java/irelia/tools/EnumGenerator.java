package irelia.tools;

import java.util.List;
import java.util.Locale;

import irelia.core.ApiKey;
import irelia.core.Irelia;
import irelia.core.Platform;
import irelia.tools.lib.IreliaEnumBuilder;

/**
 * Regenerates the enums of irelia.data from live data ({@code gradle generateEnums}).
 * Arguments: {@code champions} and/or {@code queues}; none means both. Must run
 * from the repository root.
 */
public class EnumGenerator {

	public static void main(String[] args) throws Exception {
		List<String> targets = args.length == 0 ? List.of("champions", "queues") : List.of(args);
		try (Irelia irelia = Irelia.builder(ApiKey.load()).platform(Platform.EUW1).locale(Locale.US).build()
				.start()) {
			IreliaEnumBuilder builder = new IreliaEnumBuilder(irelia);
			for (String target : targets) {
				switch (target) {
				case "champions" -> builder.buildChampions();
				case "queues" -> builder.buildQueueTypes();
				default -> throw new IllegalArgumentException("Unknown target: " + target);
				}
				System.out.println("Generated " + target);
			}
		}
	}
}
