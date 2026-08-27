package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.common.web.AbstractCrudController;
import zielinskin.preferences.api.User;
import zielinskin.preferences.api.UserService;

@RestController
@RequestMapping("/users")
class UserController extends AbstractCrudController<User, Integer, UserService> {
    public UserController(UserService service) {
        super(service);
    }
}
