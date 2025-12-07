package dev.n0fckgway.bot.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.n0fckgway.bot.config.BotProperties;
import jakarta.annotation.PostConstruct;

@Service
public class SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionService.class);

    private final Path storageFile;
    private final ObjectMapper objectMapper;
    private final Set<Long> subscribers = Collections.synchronizedSet(new TreeSet<>());

    public SubscriptionService(BotProperties properties, ObjectMapper objectMapper) {
        this.storageFile = Path.of(properties.getStorage().getSubscribersFile());
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void init() {
        loadFromDisk();
    }

    public boolean subscribe(long chatId) {
        boolean added = subscribers.add(chatId);
        persist();
        return added;
    }

    public boolean unsubscribe(long chatId) {
        boolean removed = subscribers.remove(chatId);
        persist();
        return removed;
    }

    public Set<Long> listSubscribers() {
        return Collections.unmodifiableSet(subscribers);
    }

    private void loadFromDisk() {
        if (!Files.exists(storageFile)) {
            return;
        }
        try {
            byte[] json = Files.readAllBytes(storageFile);
            if (json.length == 0) {
                return;
            }
            Set<Long> ids = objectMapper.readValue(json, new TypeReference<Set<Long>>() {
            });
            subscribers.addAll(ids);
        } catch (IOException e) {
            log.warn("Failed to load subscribers from {}", storageFile, e);
        }
    }

    private void persist() {
        try {
            if (storageFile.getParent() != null) {
                Files.createDirectories(storageFile.getParent());
            }
            byte[] json = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsBytes(new TreeSet<>(subscribers));
            Files.write(storageFile, json);
        } catch (IOException e) {
            log.warn("Failed to persist subscribers to {}", storageFile, e);
        }
    }
}
