package com.aledrivebot.driveupbot.telegram;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfig {

    @Bean
    public TelegramBot telegramBot(
            @Value("${bot_token}") String token,
            @Value("${telegram.api-url}") String apiUrl) {
        return new TelegramBot.Builder(token.trim())
                .apiUrl(apiUrl)
                .build();
    }
}