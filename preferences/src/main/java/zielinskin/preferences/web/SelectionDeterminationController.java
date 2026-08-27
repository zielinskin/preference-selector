package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.preferences.api.OptionSelectionResult;
import zielinskin.preferences.api.SelectionDeterminationService;

import java.util.Set;

@RestController
public class SelectionDeterminationController {

    private final SelectionDeterminationService selectionDeterminationService;

    public SelectionDeterminationController(SelectionDeterminationService selectionDeterminationService) {
        this.selectionDeterminationService = selectionDeterminationService;
    }

    @PostMapping("/types/{type}/options/select")
    public OptionSelectionResult makeSelection(@RequestBody Set<Integer> userIds, @PathVariable("type") String type) {
        return selectionDeterminationService.makeSelection(userIds, type);
    }
}
