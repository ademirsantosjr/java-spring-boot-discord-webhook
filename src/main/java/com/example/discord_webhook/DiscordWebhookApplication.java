package com.example.discord_webhook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class DiscordWebhookApplication {

	public static void main(String[] args) {
		SpringApplication.run(DiscordWebhookApplication.class, args);
	}

}

@RestController
@RequestMapping("/api/v1/acessos")
class AcessoController {

	@GetMapping("/{isError}")
	public ResponseEntity<String> findAll(@PathVariable Boolean isError) {
		if (isError) {
			throw new RuntimeException("Something went wrong! =(");
		}
		return ResponseEntity.ok().body("<h1>Welcome to Discord Webhook error notification<h1/>");
	}
}
