package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.common.web.AbstractCrudController;
import zielinskin.preferences.api.UserPreference;
import zielinskin.preferences.api.UserPreferenceService;

@RestController
@RequestMapping("/users/preferences")
class UserController extends AbstractCrudController<UserPreference, Integer, UserPreferenceService> {
    public UserController(UserPreferenceService service) {
        super(service);
    }
}
