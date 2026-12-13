package pengoo;

import pengoo.users.User;

// prihlaseny pouzivatel pre vsetky obrazovky.
// po odhlaseni je null.
public class Session {

    private static User currentUser;

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }
}