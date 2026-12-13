package pengoo.users;

//udaje pouzivatela prijate z REST klienta.
public record UserRequest(
        String username,
        String email,
        String password,
        String repeatPassword,
        Long preferredLanguageId,
        boolean admin
) {
}