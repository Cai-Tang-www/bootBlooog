package llp.spring.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @PostMapping("/postHello")
    public String hello() {
        return "hello";
    }

    @GetMapping("/getHello")
    public int[] hello1() {
        return new int[]{10, 20, 30};
    }
}
