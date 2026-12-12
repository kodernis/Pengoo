package pengoo.users;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pengoo.languages.Language;

import java.time.LocalDateTime;

// UserService biznis logika pre registraciu a prihlasenie.
// Kontroluje udaje od pouzivatela a az potom vola UserDao.
// Ak je nieco zle, vyhodi IllegalArgumentException s klucom prekladu chyby.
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
            throw new IllegalArgumentException("validation.required");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("validation.email");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("validation.passwordLength");
        }
        if (!password.equals(repeatPassword)) {
            throw new IllegalArgumentException("validation.passwordMismatch");
        }
        if (language == null) {
            throw new IllegalArgumentException("validation.language");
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
            throw new IllegalArgumentException("validation.duplicateUser");
        }
    }

    public User login(String email, String password) {
        User user = userDao.getByEmail(email.trim().toLowerCase());
        // BCrypt porovna zadane heslo s ulozenym hashom
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("validation.login");
        }
        return user;
    }

    public void changeUsername(User user, String newUsername) {
        if (newUsername.isBlank()) {
            throw new IllegalArgumentException("validation.usernameEmpty");
        }
        String oldUsername = user.getUsername();
        user.setUsername(newUsername.trim());
        try {
            userDao.update(user);
        } catch (DuplicateKeyException e) {
            // ak sa nepodari ulozit, vratime povodne meno
            user.setUsername(oldUsername);
            throw new IllegalArgumentException("validation.duplicateUsername");
        }
    }

    public void changeEmail(User user, String newEmail) {
        if (newEmail.isBlank() || !newEmail.contains("@")) {
            throw new IllegalArgumentException("validation.email");
        }
        String oldEmail = user.getEmail();
        user.setEmail(newEmail.trim().toLowerCase());
        try {
            userDao.update(user);
        } catch (DuplicateKeyException e) {
            user.setEmail(oldEmail);
            throw new IllegalArgumentException("validation.duplicateEmail");
        }
    }

    public void changePassword(User user, String newPassword) {
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("validation.passwordLength");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userDao.update(user);
    }

    public void changeLanguage(User user, Language language) {
        user.setPreferredLanguageId(language.getId());
        userDao.update(user);
    }
}