package pengoo.lessons;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pengoo.Factory;
import pengoo.security.AccessControl;
import java.security.Principal;

@RestController
public class UserLessonRestController {

    private final UserLessonDao dao =
            Factory.INSTANCE.getUserLessonDao();

    //kontrola, ci pouzivatel dokoncil lekciu.
    @GetMapping("/user-lessons/is-studied/{userId}/{lessonId}")
    public boolean isStudied(@PathVariable long userId, @PathVariable long lessonId, Principal principal) {

        AccessControl.checkUser(userId, principal);

        return dao.isStudied(userId, lessonId);
    }

    //oznacenie lekcie ako dokoncenej.
    @PostMapping("/user-lessons/mark-studied/{userId}/{lessonId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markStudied(@PathVariable long userId, @PathVariable long lessonId, Principal principal) {

        AccessControl.checkUser(userId, principal);

        dao.markStudied(userId, lessonId);
    }
}