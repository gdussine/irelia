package irelia.request.rate;

import java.net.http.HttpHeaders;
import java.util.ArrayList;
import java.util.List;

public class RiotRequestRates {

	private List<RiotRequestRateObject> rates;
	private String limitHeaderName, countHeaderName;

	public RiotRequestRates() {
	}

	public RiotRequestRates(String limitHeaderName, String countHeaderName ){
		this.limitHeaderName = limitHeaderName;
		this.countHeaderName = countHeaderName;

	}

	public void update(HttpHeaders headers){
        this.update(headers.firstValue(limitHeaderName).orElse(null), headers.firstValue(countHeaderName).orElse(null));
	}

	/**
	 * Updates the rates from the limit and count headers. Responses without these
	 * headers (some errors, service rate limits) keep the previous state. If the
	 * number of rate windows changes, the rates are rebuilt.
	 */
	public void update(String limitHeaders, String countHeaders) {
		if (limitHeaders == null || countHeaders == null || limitHeaders.isBlank() || countHeaders.isBlank())
			return;
		String[] limitHeaderArray = limitHeaders.split(",");
		String[] countHeaderArray = countHeaders.split(",");
		if (limitHeaderArray.length != countHeaderArray.length)
			return;
		if (rates == null || rates.size() != limitHeaderArray.length) {
			List<RiotRequestRateObject> newRates = new ArrayList<>();
			for (int i = 0; i < limitHeaderArray.length; i++) {
				newRates.add(new RiotRequestRateObject(limitHeaderArray[i], countHeaderArray[i]));
			}
			rates = newRates;
		} else
			for (int i = 0; i < countHeaderArray.length; i++) {
				rates.get(i).update(limitHeaderArray[i], countHeaderArray[i]);
			}
	}

	public long getWaitingTime() {
		if(rates == null)
			return 0;
		return rates.stream().map(x -> x.getWaitingTime()).max(Long::compareTo).orElse(0L);
	}

	public long getMaxiumTime(){
		if(rates == null)
			return 0;
		return rates.stream().map(x->x.getLimitTime()).max(Long::compareTo).orElse(0L);
	}

	@Override
	public String toString() {
		return String.valueOf(rates);
	}

}