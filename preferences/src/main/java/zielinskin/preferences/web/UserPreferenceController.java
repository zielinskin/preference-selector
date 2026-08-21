package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.common.web.AbstractCrudController;
import zielinskin.preferences.api.UserPreference;
import zielinskin.preferences.api.UserPreferenceService;

@RestController
@RequestMapping("/users/preferences")
class UserPreferenceController extends AbstractCrudController<UserPreference, Integer, UserPreferenceService> {
    public UserPreferenceController(UserPreferenceService service) {
        super(service);
    }
}
