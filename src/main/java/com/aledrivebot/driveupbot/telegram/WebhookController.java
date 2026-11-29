package com.aledrivebot.driveupbot.telegram;
import com.pengrad.telegrambot.utility.BotUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("telegram")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);
    private final String secret;

    public WebhookController(
            @Value("${webhook_secret}") String secret) {
        this.secret = secret.trim();
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webHook (
            @RequestBody String body,
            @RequestHeader(name = "X-Telegram-Bot-Api-Secret-Token", required = false) String secretoParam ){

        if (secretoParam == null || !secret.equals(secretoParam)) {
            log.warn("Petición rechazada: clave inválida");
            return ResponseEntity.status(403).build();
        }
        try{
            int id = BotUtils.parseUpdate(body).updateId();
            log.info("Update recibido, id={}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.warn("Update ilegible, descartado");
            return ResponseEntity.badRequest().build();
        }

    }

}
