# Embark on Your Own Photography Adventure (Drools 7.46.0.Final, JDK 11)

System regułowy oparty na schemacie "Embark on your own photography adventure".

Import: Eclipse -> File -> Import -> Existing Maven Projects (wymagany m2e).
Uruchomienie: klasa `photoadventure.Main`.
Albo z konsoli: `mvn compile exec:java -Dexec.mainClass=photoadventure.Main`

## Struktura
- `src/main/resources/photo.drl` - CAŁA wiedza: typy (enumy Topic/Assignment/ChoiceType, klasy Question/Answer/Recommendation),
  treści pytań, opcje odpowiedzi, opcje domyślne, typ wyboru (RadioButton/CheckBox) i reguły wnioskowania.
- `GuiBridge` - global `gui`; reguły wołają `gui.ask(...)` i `gui.recommend(...)`.
- `DroolsEngine` - kompiluje DRL, tworzy sesję, wstawia fakty `Answer`.
- `PhotoFrame` - Swing; buduje RadioButtony/CheckBoxy z tego, co dostanie z DRL.

## Zgodność z wymaganiami
- Brak treści pytań/odpowiedzi w Javie.
- Brak faktów sterujących; kolejne pytania wynikają z faktów `Answer` w pamięci roboczej.
- Wartości opcji (np. "Obcych ludzi") są jednocześnie tekstem komponentu GUI i wartością w regułach - bez numerków/kodów.
- Decyzje tylko w części `when`; w `then` brak if/else; brak `query`.
- Wnioski (`Recommendation`) wstawiane są przez reguły, nie istnieją na starcie.
- Pytanie z wyborem wielokrotnym (CheckBox): "Zestawienia"; reszta to RadioButtony; brak list rozwijanych.
