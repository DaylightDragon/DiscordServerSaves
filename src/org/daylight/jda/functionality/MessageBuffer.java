package org.daylight.jda.functionality;

import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MessageBuffer {
    private final Queue<String> buffer = new ConcurrentLinkedQueue<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final TextChannel channel;

    public MessageBuffer(TextChannel channel, long periodSeconds) {
        this.channel = channel;
        scheduler.scheduleAtFixedRate(this::flush, periodSeconds, periodSeconds, TimeUnit.SECONDS);
    }

    /** Вызывается из ЛЮБОГО потока (включая JDA event thread) */
    public void sendMessage(String line) {
        if (line != null && !line.isBlank()) {
            buffer.add(line);
        }
    }

    /** Периодическая отправка */
    private void flush() {
        if (buffer.isEmpty()) return;

        StringBuilder sb = new StringBuilder();
        String line;

        while ((line = buffer.poll()) != null) {
            sb.append(line).append("\n");
        }

        String message = sb.toString().trim();

        if (!message.isEmpty()) {
            channel.sendMessage(message).queue(); // JDA сам отправляет в своём потоке
        }
    }

    public void shutdown() {
        flush();
        scheduler.shutdown();
    }
}

