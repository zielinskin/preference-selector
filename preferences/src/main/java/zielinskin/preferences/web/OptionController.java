package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.common.web.AbstractCrudController;
import zielinskin.preferences.api.Option;
import zielinskin.preferences.api.OptionService;

@RestController
@RequestMapping("/options")
class OptionController extends AbstractCrudController<Option, Integer, OptionService> {
    public OptionController(OptionService service) {
        super(service);
    }
}
