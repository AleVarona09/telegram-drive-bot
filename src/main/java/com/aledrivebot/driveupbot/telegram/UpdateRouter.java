package com.aledrivebot.driveupbot.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;

@Component
public class UpdateRouter {

    private static final Logger log = LoggerFactory.getLogger(UpdateRouter.class);

    private final TelegramBot telegramBot;

    public UpdateRouter(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    public void handle(Update update) {
        if (update.message() == null) return;
        String texto = update.message().text();
        if (texto == null || texto.isEmpty()) return;

        String newMessage = String.format("El mensaje recibido es: %s", texto);

        SendResponse response = telegramBot.execute(
                new SendMessage(update.message().chat().id(), newMessage));

        if (!response.isOk()) {
            log.warn("Envio fallido: {} {}", response.errorCode(), response.description());
        }
    }

}
