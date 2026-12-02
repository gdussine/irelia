package irelia.request.rate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("UnitTest")
public class RiotRequestRateTests {

    @ParameterizedTest
    @CsvSource({ "20:1, 20, 1", "100:120, 100, 120", "20000:10, 20000, 10", "1200000:600, 1200000, 600",
            "' 30:10 ', 30, 10" })
    public void parsesValidRates(String header, int count, int time) {
        RiotRequestRate rate = new RiotRequestRate(header);
        assertEquals(count, rate.getCount());
        assertEquals(time, rate.getTime());
    }

    @ParameterizedTest
    @CsvSource({ "garbage", "20", "20:", ":1", "20:1:3", "-1:1" })
    public void invalidRatesAreZero(String header) {
        RiotRequestRate rate = new RiotRequestRate(header);
        assertEquals(0, rate.getCount());
        assertEquals(0, rate.getTime());
    }
}
