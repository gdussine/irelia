package irelia.core;

import java.io.InputStream;
import java.util.Properties;

/** Validation and loading of the Riot API key. */
public final class ApiKey {

	public static final String DEFAULT_ENV = "RIOT_API_KEY";
	public static final String DEFAULT_PROPERTIES = "secrets.properties";
	public static final String PROPERTY = "apikey";

	private static final String PREFIX = "RGAPI";
	private static final int MIN_LENGTH = 10;

	private ApiKey() {
	}

	public static boolean isValid(String key) {
		return key != null && key.length() >= MIN_LENGTH && key.startsWith(PREFIX);
	}

	/** Returns the key if it is valid, or throws {@link IreliaException#keyIllegal()}. */
	public static String validate(String key) {
		if (!isValid(key))
			throw IreliaException.keyIllegal();
		return key;
	}

	/** Reads the key from an environment variable. */
	public static String fromEnv(String variable) {
		String key = System.getenv(variable);
		if (key == null || key.isBlank())
			throw IreliaException.keyNotFound(new IllegalStateException("Environment variable %s not set".formatted(variable)));
		return validate(key.trim());
	}

	/** Reads the key from the {@value #PROPERTY} property of a classpath resource. */
	public static String fromProperties(String resource) {
		Properties properties = new Properties();
		try (InputStream in = ApiKey.class.getClassLoader().getResourceAsStream(resource)) {
			if (in == null)
				throw new IllegalStateException("Resource %s not found".formatted(resource));
			properties.load(in);
		} catch (Exception e) {
			throw IreliaException.keyNotFound(e);
		}
		return validate(properties.getProperty(PROPERTY));
	}

	/**
	 * Reads the key from the {@value #DEFAULT_ENV} environment variable, or else
	 * from the {@value #DEFAULT_PROPERTIES} classpath resource.
	 */
	public static String load() {
		String env = System.getenv(DEFAULT_ENV);
		if (env != null && !env.isBlank())
			return validate(env.trim());
		return fromProperties(DEFAULT_PROPERTIES);
	}
}
