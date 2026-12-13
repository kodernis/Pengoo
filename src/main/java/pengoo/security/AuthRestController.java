package pengoo.security;

import org.springframework.web.bind.annotation.*;
import pengoo.Factory;
import pengoo.users.User;

import java.security.Principal;

//spracovanie prihlasenia pouzivatela.
@RestController
public class AuthRestController {

    @PostMapping("/auth/login")
    public User login(Principal principal) {
        return Factory.INSTANCE.getUserDao()
                .getByEmail(principal.getName());
    }
}