package pengoo.languages;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// jazyk (tabulka language).
// Lombok (https://projectlombok.org) - gettery, settery, equals, hashCode, konstruktory.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Language {

    private Long id;
    private String code;   // sk, uk
    private String name;   // nazov jazyka

    // ComboBox ukazuje toString(), preto iba nazov.
    @Override
    public String toString() {
        return name;
    }
}