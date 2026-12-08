package pengoo;

import pengoo.users.User;

// Session pamata si prihlaseneho pouzivatela, aby ho videli vsetky obrazovky.
// Po prihlaseni sa nastavi, po odhlaseni sa vymaze (null).
public class Session {

    private static User currentUser;

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }
}