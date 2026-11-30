package com.aledrivebot.driveupbot.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class AccessGuard {

    private static final Logger log = LoggerFactory.getLogger(AccessGuard.class);
    private final Set<Long> allowedIds;
    private final Set<String> allowedUsername;

    public AccessGuard(
            @Value("${telegram.allows_id:}") String loadedIds,
            @Value("${telegram.allows_username:}") String loadedUsername){

        this.allowedIds = Arrays.stream(loadedIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toUnmodifiableSet());

        this.allowedUsername = Arrays.stream(loadedUsername.split(","))
                .map(AccessGuard::normalize)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());

        if (allowedIds.isEmpty() && allowedUsername.isEmpty()) {
            log.info("Listas de acceso vacías.");
        } else {
            log.info("Acceso a {} usuarios por id y a {} usuarios por username.",
                    allowedIds.size(), allowedUsername.size());
        }
    }

    public boolean isAllowed(Long userId, String username) {

        boolean idOk = userId != null && allowedIds.contains(userId);

        String name = normalize(username);
        boolean nameOk = !name.isEmpty() && allowedUsername.contains(name);

        return idOk || nameOk;
    }

    private static String normalize(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.startsWith("@")) s = s.substring(1);
        return s.toLowerCase(Locale.ROOT);
    }

}
