package com.example.tp3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class TicketExporter {

    private TicketExporter() {
    }

    public static void exportToCsv(Collection<SupportTicket> tickets, String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Chemin CSV invalide");
        }

        Path path = Path.of(filePath);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> lines = new ArrayList<>();
        lines.add("id;title;customer_name;priority;created_at;description;urgent;status");
        for (SupportTicket ticket : tickets) {
            String line = ticket.getId() + ";"
                + csv(ticket.getTitle()) + ";"
                + csv(ticket.getCustomerName()) + ";"
                + csv(ticket.getPriority()) + ";"
                + ticket.getCreatedAt() + ";"
                + csv(ticket.getDescription()) + ";"
                + ticket.isUrgent() + ";"
                + csv(ticket.getStatus());
            lines.add(line);
        }

        Files.write(path, lines, StandardCharsets.UTF_8);
    }

    private static String csv(String value) {
        String safe = value == null ? "" : value;
        boolean needsQuotes = safe.contains(";") || safe.contains("\"") || safe.contains("\n") || safe.contains("\r");
        if (!needsQuotes) {
            return safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}