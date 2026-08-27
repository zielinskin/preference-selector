package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.common.web.AbstractCrudController;
import zielinskin.preferences.api.OptionSelectionResult;
import zielinskin.preferences.api.OptionSelectionResultService;

@RestController
@RequestMapping("/selection-results")
class OptionSelectionResultController extends AbstractCrudController<OptionSelectionResult, Integer, OptionSelectionResultService> {
    public OptionSelectionResultController(OptionSelectionResultService service) {
        super(service);
    }
}
