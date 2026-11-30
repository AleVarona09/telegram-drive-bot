package com.aledrivebot.driveupbot.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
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
    private final AccessGuard accessGuard;

    public UpdateRouter(TelegramBot telegramBot, AccessGuard accessGuard) {
        this.telegramBot = telegramBot;
        this.accessGuard = accessGuard;
    }

    public void handle(Update update) {
        if (update.message() == null) return;

        String texto = update.message().text();
        if (texto == null || texto.isEmpty()) return;

        User from = update.message().from();
        long id = from.id();
        String username = from.username();
        boolean isAllowed = accessGuard.isAllowed(id, username);

        SendResponse response;

        if (isAllowed) {
            String newMessage = String.format("El mensaje recibido es: %s", texto);

            response = telegramBot.execute(
                new SendMessage(update.message().chat().id(), newMessage));
        }else {
            log.warn("Acceso denegado, userId={}, username={}", id, username);
            return;
        }

        if (!response.isOk()) {
            log.warn("Envio fallido: {} {}", response.errorCode(), response.description());
        }
    }

}
