package pengoo;

import java.util.Locale;
import java.util.ResourceBundle;

// Sprava aktualneho jazyka aplikacie.
public class I18n {

    private static Locale locale = getSystemLocale();

    // Vyber podporovaneho systemoveho jazyka.
    private static Locale getSystemLocale() {
        String language = Locale.getDefault().getLanguage();

        if (language.equals("uk")) {
            return Locale.forLanguageTag("uk");
        }

        return Locale.forLanguageTag("sk");
    }

    // Nastavenie preferovaneho jazyka pouzivatela.
    public static void setLanguage(String language) {
        locale = Locale.forLanguageTag(language);
    }

    // Navrat k systemovemu jazyku po odhlaseni.
    public static void resetLanguage() {
        locale = getSystemLocale();
    }

    // Nacitanie prekladov pre aktualny jazyk.
    public static ResourceBundle getBundle() {
        return ResourceBundle.getBundle("i18n.messages", locale);
    }

    // Ziskanie prekladu podla kluca.
    public static String get(String key) {
        return getBundle().getString(key);
    }
}