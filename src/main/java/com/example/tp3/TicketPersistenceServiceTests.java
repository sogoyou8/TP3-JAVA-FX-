package com.example.tp3;

import java.time.LocalDate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TicketPersistenceServiceTests {

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        TicketDao dao = new SQLiteTicketDao();
        TicketPersistenceService service = new TicketPersistenceService(dao);

        service.deleteAllTickets();
        assert service.getTickets().isEmpty() : "Liste observable attendue vide";

        service.createTicket(new SupportTicket(
            "VPN inaccessible",
            "Societe Delta",
            "Critique",
            LocalDate.now(),
            "Le VPN de production ne fonctionne plus.",
            true,
            "En cours"
        ));

        service.createTicket(new SupportTicket(
            "Question contrat",
            "Client Beta",
            "Faible",
            LocalDate.now(),
            "Besoin d'une precision sur le contrat.",
            false,
            "Nouveau"
        ));

        assert service.getTickets().size() == 2 : "Deux tickets attendus";

        List<SupportTicket> found = service.search("vpn");
        assert found.size() == 1 : "Recherche VPN doit renvoyer un seul ticket";
        assert found.get(0).getTitle().toLowerCase().contains("vpn") : "Mauvais ticket retourne";

        try {
            TicketExporter.exportToCsv(service.getTickets(), "exports/tickets_export.csv");
        } catch (Exception e) {
            throw new IllegalStateException("Export CSV impossible", e);
        }
        assert Files.exists(Path.of("exports/tickets_export.csv")) : "Le CSV doit etre genere";

        service.deleteAllTickets();
        assert service.getTickets().isEmpty() : "deleteAllTickets doit vider la liste";

        System.out.println("TicketPersistenceServiceTests OK");
    }
}