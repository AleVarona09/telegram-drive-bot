package com.aledrivebot.driveupbot.telegram;

import com.pengrad.telegrambot.model.Update;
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
    private final UpdateRouter updateRouter;

    public WebhookController(
            @Value("${webhook_secret}") String secret, UpdateRouter updateRouter) {
        this.secret = secret.trim();
        this.updateRouter = updateRouter;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webHook(
            @RequestBody String body,
            @RequestHeader(name = "X-Telegram-Bot-Api-Secret-Token", required = false) String secretoParam) {

        if (secretoParam == null || !secret.equals(secretoParam)) {
            log.warn("Petición rechazada: clave inválida");
            return ResponseEntity.status(403).build();
        }

        Update update;

        try {
            update = BotUtils.parseUpdate(body);
        } catch (Exception e) {
            log.warn("Update ilegible, descartado");
            return ResponseEntity.badRequest().build();
        }

        log.info("Recibido: {}", update.updateId());

        try {
            updateRouter.handle(update);
        } catch (Exception e) {
            log.error("Error procesando: Id = {}", update.updateId(), e);
        }

        return ResponseEntity.ok().build();
    }

}
