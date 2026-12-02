package irelia.request.rate;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RiotRequestRate {

	private int count, time;

	// Whole value "count:seconds". Riot limits can be large (e.g. "1200000:600").
	private static final Pattern PATTERN = Pattern.compile("(\\d{1,9}):(\\d{1,9})");

	/** Parses "count:seconds"; an invalid value gives 0:0. */
	public RiotRequestRate(String header) {
		if (header != null) {
			Matcher matcher = PATTERN.matcher(header.trim());
			if (matcher.matches()) {
				this.count = Integer.parseInt(matcher.group(1));
				this.time = Integer.parseInt(matcher.group(2));
			}
		}
	}

	public int getCount() {
		return count;
	}

	public int getTime() {
		return time;
	}

	@Override
	public String toString() {
		return "%dr/%ds".formatted(count, time);
	}

	@Override
	public int hashCode() {
		return Objects.hash(count, time);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RiotRequestRate other = (RiotRequestRate) obj;
		return count == other.count && time == other.time;
	}

}