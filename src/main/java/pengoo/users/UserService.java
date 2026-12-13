package pengoo.users;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pengoo.languages.Language;

import java.time.LocalDateTime;
import java.util.List;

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
        //registracia cez REST server.
        if (userDao instanceof RestUserDao restUserDao) {
            return restUserDao.register(new UserRequest(
                    username,
                    email,
                    password,
                    repeatPassword,
                    language == null ? null : language.getId(),
                    false
            ));
        }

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

        //prihlasovanie cez REST server.
        if (userDao instanceof RestUserDao restUserDao) {
            return restUserDao.login(email, password);
        }

        User user = userDao.getByEmail(email.trim().toLowerCase());

        if (user == null || !passwordEncoder.matches(
                password, user.getPasswordHash())) {

            throw new IllegalArgumentException("validation.login");
        }

        return user;
    }

    public void changeUsername(User user, String newUsername) {
        //zmena mena cez REST.
        if (userDao instanceof RestUserDao restUserDao) {
            User updated = restUserDao.changeUsername(newUsername);
            user.setUsername(updated.getUsername());
            return;
        }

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

        //zmena e-mailu cez REST.
        if (userDao instanceof RestUserDao restUserDao) {
            User updated = restUserDao.changeEmail(newEmail);

            restUserDao.updateCredentials(updated.getEmail(), null);
            user.setEmail(updated.getEmail());
            return;
        }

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

        //zmena hesla cez REST.
        if (userDao instanceof RestUserDao restUserDao) {
            restUserDao.changePassword(newPassword);
            restUserDao.updateCredentials(user.getEmail(), newPassword);
            return;
        }

        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("validation.passwordLength");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userDao.update(user);
    }

    public void changeLanguage(User user, Language language) {
        //zmena jazyka cez REST.
        if (userDao instanceof RestUserDao restUserDao) {
            User updated = restUserDao.changeLanguage(language.getId());
            user.setPreferredLanguageId(updated.getPreferredLanguageId());
            return;
        }

        user.setPreferredLanguageId(language.getId());
        userDao.update(user);
    }

    // ===== Admin panel =====
    public List<User> getAllUsers() {
        return userDao.getAll();
    }

    // admin vytvori noveho pouzivatela - rovnake kontroly ako pri registracii
    public User createUser(String username, String email, String password, Language language, boolean admin) {
        //vytvorenie pouzivatela administratorom cez REST.
        if (userDao instanceof RestUserDao restUserDao) {
            return restUserDao.save(new UserRequest(
                    username,
                    email,
                    password,
                    password,
                    language == null ? null : language.getId(),
                    admin
            ));
        }

        User user = register(username, email, password, password, language);
        if (admin) {
            user.setAdmin(true);
            userDao.update(user);
        }
        return user;
    }

    // admin upravi pouzivatela; prazdne heslo = heslo sa nemeni
    public void updateUser(User target, String username, String email,
                           String newPassword, Language language,
                           boolean admin, User currentUser) {

        //uprava pouzivatela cez REST.
        if (userDao instanceof RestUserDao restUserDao) {

            restUserDao.update(target.getId(), new UserRequest(
                    username,
                    email,
                    newPassword,
                    newPassword,
                    language == null ? null : language.getId(),
                    admin
            ));

            target.setUsername(username.trim());
            target.setEmail(email.trim().toLowerCase());
            target.setPreferredLanguageId(language.getId());
            target.setAdmin(admin);

            if (target.getId().equals(currentUser.getId())) {
                restUserDao.updateCredentials(
                        target.getEmail(), newPassword);

                currentUser.setUsername(target.getUsername());
                currentUser.setEmail(target.getEmail());
                currentUser.setPreferredLanguageId(
                        target.getPreferredLanguageId());
                currentUser.setAdmin(target.isAdmin());
            }

            return;
        }

        if (username.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("validation.required");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("validation.email");
        }
        if (language == null) {
            throw new IllegalArgumentException("validation.language");
        }
        if (!newPassword.isEmpty() && newPassword.length() < 6) {
            throw new IllegalArgumentException("validation.passwordLength");
        }
        if (target.getId().equals(currentUser.getId()) && !admin) {
            throw new IllegalArgumentException("admin.error.ownAdmin");
        }

        target.setUsername(username.trim());
        target.setEmail(email.trim().toLowerCase());
        target.setPreferredLanguageId(language.getId());
        target.setAdmin(admin);
        if (!newPassword.isEmpty()) {
            target.setPasswordHash(passwordEncoder.encode(newPassword));
        }
        try {
            userDao.update(target);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("validation.duplicateUser");
        }
    }

    // admin nemoze vymazat sam seba
    public void deleteUser(User target, User currentUser) {
        if (target.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("admin.error.deleteSelf");
        }
        userDao.delete(target.getId());
    }

    //ohlasenie pouzivatela.
    public void logout() {
        if (userDao instanceof RestUserDao restUserDao) {
            restUserDao.logout();
        }
    }
}
