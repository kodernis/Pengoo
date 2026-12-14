package pengoo;

import java.util.Locale;
import java.util.ResourceBundle;

// jazyk aplikacie.
public class I18n {

    private static Locale locale = getSystemLocale();

    // systemovy jazyk ak ho podporujeme.
    private static Locale getSystemLocale() {
        String language = Locale.getDefault().getLanguage();

        if (language.equals("uk")) {
            return Locale.forLanguageTag("uk");
        }

        return Locale.forLanguageTag("sk");
    }

    // jazyk pouzivatela.
    public static void setLanguage(String language) {
        locale = Locale.forLanguageTag(language);
    }

    // po odhlaseni systemovy jazyk.
    public static void resetLanguage() {
        locale = getSystemLocale();
    }

    // nacitanie prekladov.
    public static ResourceBundle getBundle() {
        return ResourceBundle.getBundle("i18n.messages", locale);
    }

    // preklad podla kluca.
    public static String get(String key) {
        return getBundle().getString(key);
    }
}