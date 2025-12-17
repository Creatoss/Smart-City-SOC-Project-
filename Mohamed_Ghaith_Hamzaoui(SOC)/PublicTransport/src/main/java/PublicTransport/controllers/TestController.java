package PublicTransport.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Public Transport", description = "Public transport management")
public class TestController {

    @GetMapping("/ping")
    @Operation(summary = "Ping", description = "Simple ping endpoint")
    public String ping() {
        return "pong";
    }

    @GetMapping("/test")
    @Operation(summary = "Test", description = "Test endpoint")
    public String test() {
        return "API is working!";
    }
}