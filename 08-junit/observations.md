# Notatki z laboratorium

## Ocena początkowego testu

- Dlaczego asercja nie wystarcza do sprawdzenia rabatu:
  Asercja `assertTrue(result >= 0)` sprawdza tylko, czy cena nie jest ujemna, a nie czy rabat został poprawnie obliczony. Dla ceny 5000 groszy, poziomu SILVER i braku abonamentu oczekiwany wynik to 4000 groszy, ale kalkulator zwraca 4500 groszy. Mimo tego test przechodzi.

## Przypadki przed pisaniem testów

| Dane wejściowe | Oczekiwany wynik ze specyfikacji | Wykrywany błąd |
| --- | --- | --- |
| 4999, STANDARD, false | 4999 | Błędne naliczenie rabatu poniżej progu |
| 5000, STANDARD, false | 4500 | Brak rabatu dokładnie na progu |
| 5001, STANDARD, false | 4501 | Błędny rabat powyżej progu |
| 1000, SILVER, false | 900 | Nieprawidłowy rabat 10% |
| 1000, GOLD, false | 800 | Nieprawidłowy rabat 20% |
| 5000, SILVER, false | 4000 | Brak dodatkowego rabatu 500 gr |
| 101, SILVER, false | 90 | Nieprawidłowe zaokrąglenie |
| 101, GOLD, false | 80 | Nieprawidłowe zaokrąglenie |
| 6000, GOLD, true | 0 | Naliczenie opłaty abonentowi |
| 0, STANDARD, false | 0 | Nieprawidłowa obsługa dolnej granicy |
| 1000000, STANDARD, false | 999500 | Nieprawidłowa obsługa górnej granicy |
| -1, STANDARD, false | IllegalArgumentException | Akceptacja ujemnej ceny |
| 1000001, GOLD, false | IllegalArgumentException | Akceptacja ceny powyżej limitu |
| -1, SILVER, true | IllegalArgumentException | Brak walidacji ceny abonenta |
| 1000001, GOLD, true | IllegalArgumentException | Brak walidacji ceny abonenta |


## Naprawa błędu

- Reguła naruszona przez kod: Dodatkowy rabat 500 groszy powinien być naliczany, gdy cena bazowa wynosi co najmniej 5000 groszy.
- Test, który był czerwony przed poprawką: shouldCalculateCorrectPrice (przypadki 5000 STANDARD false oraz 5000 SILVER false).
- Wynik oczekiwany i otrzymany przed poprawką: STANDARD — oczekiwano 4500, otrzymano 5000; SILVER — oczekiwano 4000, otrzymano 4500.

## Przegląd propozycji testów

| Propozycja | Oczekiwany wynik ze specyfikacji | Decyzja i uzasadnienie |
| --- | --- | --- |
| silverAtThreshold | 4000 | Poprawić. Test oczekuje 4500 zamiast 4000. |
| goldGetsDiscount | 4300 | Poprawić. Asercja `assertTrue(result < 6000)` jest zbyt słaba. |
| subscriberPaysNothing | 0 | Pominąć. Test jest poprawny, ale taki przypadek już istnieje. |

- Błędna cena, którą przepuściłaby słaba asercja: np. 5900 zamiast 4300 w teście goldGetsDiscount.
- Dodany przypadek lub istniejące testy sprawdzające te same zachowania: przypadki 5000 SILVER false oraz 6000 GOLD true już istniały. Dodano test dla 6000 GOLD false z oczekiwanym wynikiem 4300.


## Mockito

- Co daje `verify` ponad asercję wyniku:
  `verify(catalog).findPrice("book-42")` sprawdza, czy usługa rzeczywiście wywołała metodę katalogu dla podanego identyfikatora. Sama asercja wyniku sprawdza tylko zwróconą cenę.

- Czego te testy nie dowodzą o prawdziwym katalogu:
  Testy nie potwierdzają poprawności działania rzeczywistego katalogu, ponieważ korzystają z mocka, który zwraca wcześniej ustalone wartości.

- Propozycja testu integracyjnego:
  Test z rzeczywistą implementacją PriceCatalog, który sprawdza pobranie ceny audiobooka z katalogu oraz prawidłowe obliczenie ceny końcowej przez PricingService.
