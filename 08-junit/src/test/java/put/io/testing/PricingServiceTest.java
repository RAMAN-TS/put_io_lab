package put.io.testing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingServiceTest {

    @Test
    void shouldCalculateCorrectPrice() {
        PriceCatalog catalog = mock(PriceCatalog.class);
        when(catalog.findPrice("book-42")).thenReturn(6000L);

        PricingService service = new PricingService(
                catalog, new AudiobookPriceCalculator());

        long result = service.quote(
                "book-42", LoyaltyLevel.SILVER, false);

        assertEquals(4900L, result);
        verify(catalog).findPrice("book-42");
    }

    @Test
    void shouldRejectInvalidCatalogPriceForSubscriber() {
        PriceCatalog catalog = mock(PriceCatalog.class);
        when(catalog.findPrice("book-42")).thenReturn(-1L);

        PricingService service = new PricingService(
                catalog, new AudiobookPriceCalculator());

        assertThrows(IllegalArgumentException.class,
                () -> service.quote(
                        "book-42", LoyaltyLevel.STANDARD, true));

        verify(catalog).findPrice("book-42");
    }

    @Test
    void shouldPropagateCatalogException() {
        PriceCatalog catalog = mock(PriceCatalog.class);

        IllegalStateException failure =
                new IllegalStateException("Katalog niedostepny");

        when(catalog.findPrice("book-42")).thenThrow(failure);

        PricingService service = new PricingService(
                catalog, new AudiobookPriceCalculator());

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> service.quote(
                        "book-42", LoyaltyLevel.STANDARD, false));

        assertSame(failure, thrown);
        verify(catalog).findPrice("book-42");
    }
}
