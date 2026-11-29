package com.aledrivebot.driveupbot.telegram;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SetWebhook;
import com.pengrad.telegrambot.response.BaseResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class WebhookRegistrar implements ApplicationRunner {

    private static  final Logger log = LoggerFactory.getLogger(WebhookRegistrar.class);

    private final TelegramBot telegramBot;
    private final String url;
    private final String secret;

    public WebhookRegistrar(
            TelegramBot telegramBot,
            @Value("${telegram.webhook-url}") String url,
            @Value("${webhook_secret}") String secret) {
        this.telegramBot = telegramBot;
        this.url = url;
        this.secret = secret;
    }

    @Override
    public void run(ApplicationArguments args) {
        BaseResponse response = telegramBot.execute(
                new SetWebhook().url(url).secretToken(secret.trim()));
        if (response.isOk()) {
            log.info("Webhook registrado en {}", url);
        } else {
            log.error("setWebhook falló: {} {}", response.errorCode(), response.description());
        }
    }

}
