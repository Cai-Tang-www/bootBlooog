package llp.spring.controller;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** 课后第2题：Axios 常见传参与 Spring Boot 接收方式的可运行验证接口。 */
@RestController
@RequestMapping("/demo")
public class AxiosDemoController {
    @PostMapping("/object")
    public Map<String, Object> oneObject(@RequestBody DemoObject object) {
        return response("object", object);
    }

    @PostMapping(value = "/string", consumes = "text/plain")
    public Map<String, Object> oneString(@RequestBody String text) {
        return response("string", text);
    }

    @PostMapping("/integer")
    public Map<String, Object> oneInteger(@RequestBody Integer number) {
        return response("integer", number);
    }

    @PostMapping("/two-objects")
    public Map<String, Object> twoObjects(@RequestBody TwoObjectsRequest request) {
        return response("two-objects", request);
    }

    @PostMapping("/two-simple")
    public Map<String, Object> twoSimple(@RequestParam String name, @RequestParam Integer age) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("name", name);
        values.put("age", age);
        return response("two-simple", values);
    }

    private Map<String, Object> response(String type, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("type", type);
        result.put("data", data);
        return result;
    }

    @Data
    @NoArgsConstructor
    public static class DemoObject {
        private String name;
        private Integer count;
    }

    @Data
    @NoArgsConstructor
    public static class TwoObjectsRequest {
        private DemoObject first;
        private DemoObject second;
    }
}
