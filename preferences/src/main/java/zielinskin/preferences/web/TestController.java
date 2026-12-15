package zielinskin.preferences.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import zielinskin.preferences.api.TestDeserialization;

@RestController
class TestController {

    @PostMapping("/test/deserialization")
    public void test(@RequestBody TestDeserialization testDeserialization) {
        assert testDeserialization != null;
    }

}
