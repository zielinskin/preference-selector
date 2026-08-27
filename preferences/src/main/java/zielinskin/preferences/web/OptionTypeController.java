package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.common.web.AbstractCrudController;
import zielinskin.preferences.api.OptionType;
import zielinskin.preferences.api.OptionTypeService;

@RestController
@RequestMapping("/option-types")
class OptionTypeController extends AbstractCrudController<OptionType, Integer, OptionTypeService> {
    public OptionTypeController(OptionTypeService service) {
        super(service);
    }
}
