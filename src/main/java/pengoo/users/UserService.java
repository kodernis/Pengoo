package pengoo.users;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pengoo.languages.Language;

import java.time.LocalDateTime;

// UserService biznis logika pre registraciu a prihlasenie.
// Kontroluje udaje od pouzivatela a az potom vola UserDao.
// Ak je nieco zle, vyhodi IllegalArgumentException so spravou pre pouzivatela.
public class UserService {

    private final UserDao userDao;

    // BCrypt zo Spring Security Crypto (https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html)
    // z hesla vytvori hash, z ktoreho sa povodne heslo neda ziskat spat
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User register(String username, String email, String password, String repeatPassword, Language language) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Vyplň všetky polia.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Neplatný e-mail.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Heslo musí mať aspoň 6 znakov.");
        }
        if (!password.equals(repeatPassword)) {
            throw new IllegalArgumentException("Heslá sa nezhodujú.");
        }
        if (language == null) {
            throw new IllegalArgumentException("Vyber jazyk.");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setPreferredLanguageId(language.getId());
        user.setAdmin(false);
        user.setCreatedAt(LocalDateTime.now());

        try {
            return userDao.save(user);
        } catch (DuplicateKeyException e) {
            // meno aj e-mail su v tabulke users UNIQUE, databaza nedovoli ulozit rovnake druhy raz
            throw new IllegalArgumentException("Používateľ s týmto menom alebo e-mailom už existuje.");
        }
    }

    public User login(String email, String password) {
        User user = userDao.getByEmail(email.trim().toLowerCase());
        // BCrypt porovna zadane heslo s ulozenym hashom
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Nesprávny e-mail alebo heslo.");
        }
        return user;
    }
}