package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Sample endpoint that remains untraced when annotation-required mode is enabled.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@RestController
@RequestMapping("/demo")
public class UntracedController {

    @GetMapping("/untraced")
    public ResponseEntity<Map<String, String>> untraced() {
        return ResponseEntity.ok(Map.of("message", "untraced"));
    }
}
