package dev.masanting.rjaycarl.demo.torrestraceconsumer;

import dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Sample traced endpoints used by the consumer application.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@RestController
@RequestMapping("/demo")
@EnableTorresTrace
public class EchoController {

    @GetMapping("/echo")
    public ResponseEntity<Map<String, String>> echo(
            @RequestHeader(name = "X-Correlation-ID", required = false, defaultValue = "-") String correlationId) {
        return ResponseEntity.ok(Map.of("correlationId", correlationId, "message", "traced"));
    }

    @GetMapping("/excluded")
    public ResponseEntity<Map<String, String>> excluded() {
        return ResponseEntity.ok(Map.of("message", "excluded"));
    }

    @PostMapping("/payload")
    public ResponseEntity<Map<String, String>> payload(@RequestBody String payload) {
        return ResponseEntity.ok(Map.of("payload", payload));
    }
}
