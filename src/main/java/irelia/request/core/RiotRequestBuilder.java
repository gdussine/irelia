package irelia.request.core;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.core.Platform;
import irelia.core.Region;

public class RiotRequestBuilder<T> {

	protected final static String API_TOKEN_HEADER = "X-Riot-Token";

	private String uri;
	private String platform;
	private RiotRequestType requestType;
	private final String key;
	private Duration timeout = IreliaContext.DEFAULT_REQUEST_TIMEOUT;
	private TypeReference<T> type;
	private String endpoint;
	private final Map<String, String> query = new LinkedHashMap<>();

	public RiotRequestBuilder(String key, TypeReference<T> type) {
		this.key = key;
		this.type = type;
	}

	public RiotRequestBuilder<T> setRequestType(RiotRequestType requestType) {
		this.requestType = requestType;
		return this;
	}

	/**
	 * The path, formatted with its URL-encoded arguments. The unformatted template is the endpoint, the key of the
	 * method rate limit: query parameters go to {@link #addQuery(String, Object)}, never into the template.
	 */
	public RiotRequestBuilder<T> setURI(String uri, Object... args) {
		this.endpoint = uri;
		Object[] encodedArgs = new String[args.length];
		for (int i = 0; i < args.length; i++) {
			encodedArgs[i] = encode(args[i]);
		}
		this.uri = uri.formatted(encodedArgs);
		return this;
	}

	/** Adds the URL-encoded query parameter {@code name=value}; a {@code null} value is skipped. */
	public RiotRequestBuilder<T> addQuery(String name, Object value) {
		if (value != null)
			this.query.put(encode(name), encode(value));
		return this;
	}

	/** Adds every non-null parameter, in the iteration order of the map. */
	public RiotRequestBuilder<T> addQuery(Map<String, ?> parameters) {
		parameters.forEach(this::addQuery);
		return this;
	}

	private static String encode(Object value) {
		return URLEncoder.encode(value.toString(), StandardCharsets.UTF_8).replace("+", "%20");
	}

	public RiotRequestBuilder<T> setPlatform(Region region) {
		this.platform = region.name().toLowerCase();
		return this;
	}

	public RiotRequestBuilder<T> setTimeout(Duration timeout) {
		this.timeout = timeout;
		return this;
	}

	public RiotRequestBuilder<T> setPlatform(Platform platform) {
		this.platform = platform.name().toLowerCase();
		return this;
	}

	public RiotRequest<T> build() {
		String path = query.isEmpty() ? this.uri
				: this.uri + query.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue())
						.collect(Collectors.joining("&", "?", ""));
		URI urlString = URI.create(requestType.url(platform, path));
		HttpRequest.Builder request = HttpRequest.newBuilder().GET().uri(urlString).timeout(timeout);
		if (requestType.equals(RiotRequestType.API)) {
			request.header(API_TOKEN_HEADER, key);
		}
		return new RiotRequest<T>(request.build(), requestType, type, endpoint);
	}
}
