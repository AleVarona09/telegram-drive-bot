package com.aledrivebot.driveupbot.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.GetMe;
import com.pengrad.telegrambot.response.GetMeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ConnectionCheck implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ConnectionCheck.class);
    private final TelegramBot bot;

    public ConnectionCheck(TelegramBot bot) {
        this.bot = bot;
    }

    @Override
    public void run(ApplicationArguments args) {
        GetMeResponse response = bot.execute(new GetMe());
        if (response.isOk()) {
            log.info("Conectado como @{}", response.user().username());
        } else {
            log.error("getMe falló: {} {}", response.errorCode(), response.description());
        }
    }
}