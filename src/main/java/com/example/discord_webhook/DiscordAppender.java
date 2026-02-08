package com.example.discord_webhook;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DiscordAppender extends AppenderBase<ILoggingEvent> {

    private static final String WEBHOOK_URL = System.getenv("DISCORD_WEBHOOK_URL");
    private static final Logger log = LoggerFactory.getLogger(DiscordAppender.class);
    private final RestTemplate restTemplate;
    private final Map<String, Long> lastSentCache = new ConcurrentHashMap<>();

    private static final long SILENCE_PERIOD = 10_000;

    public DiscordAppender() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    protected void append(ILoggingEvent eventObject) {
        try {
            String errorMessage = eventObject.getFormattedMessage();
            long now = System.currentTimeMillis();

            if (isAllowedToSend(errorMessage, now)) {
                sendToDiscord(eventObject);
                lastSentCache.put(errorMessage, now);
            }
        } catch (Exception e) {
            log.warn("Nao foi possivel notificar Discord: {}", e.getMessage());
        }
    }

    private boolean isAllowedToSend(String msg, long now) {
        Long lastSent = lastSentCache.get(msg);
        return lastSent == null || (now - lastSent) > SILENCE_PERIOD;
    }

    private void sendToDiscord(ILoggingEvent event) {
        String clientName = System.getProperty("client.name", "Desconhecido");
        String content = String.format("## 🚨 Erro no Servidor\n**Cliente:** `%s`\n**Mensagem:** %s",
                clientName, event.getFormattedMessage());

        Map<String, Object> body = new HashMap<>();
        body.put("content", content);
        restTemplate.postForEntity(WEBHOOK_URL, body, String.class);
        clearOldCache();
    }

    private void clearOldCache() {
        if (lastSentCache.size() > 500) { lastSentCache.clear(); }
    }
}
