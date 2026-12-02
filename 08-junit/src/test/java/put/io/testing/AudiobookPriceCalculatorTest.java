package put.io.testing;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AudiobookPriceCalculatorTest {

    @ParameterizedTest(name = "Cena {0}, poziom {1}, abonament {2}, oczekiwane {3}")
    @CsvSource({
        "6000, GOLD, false, 4300",
        "4999, STANDARD, false, 4999",
        "5000, STANDARD, false, 4500",
        "5001, STANDARD, false, 4501",
        "1000, SILVER, false, 900",
        "1000, GOLD, false, 800",
        "5000, SILVER, false, 4000",
        "101, SILVER, false, 90",
        "101, GOLD, false, 80",
        "1000, STANDARD, true, 0",
        "6000, SILVER, true, 0",
        "6000, GOLD, true, 0",
        "0, STANDARD, false, 0",
        "1000000, STANDARD, false, 999500"
    })
    void shouldCalculateCorrectPrice(
            long basePrice,
            LoyaltyLevel level,
            boolean subscriber,
            long expected) {

        AudiobookPriceCalculator calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(basePrice, level, subscriber);

        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "Niepoprawna cena {0}, poziom {1}, abonament {2}")
    @CsvSource({
        "-1, STANDARD, false",
        "1000001, GOLD, false",
        "-1, SILVER, true",
        "1000001, GOLD, true"
    })
    void shouldRejectInvalidPrice(
            long basePrice,
            LoyaltyLevel level,
            boolean subscriber) {

        AudiobookPriceCalculator calculator = new AudiobookPriceCalculator();

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(basePrice, level, subscriber));
    }
}
