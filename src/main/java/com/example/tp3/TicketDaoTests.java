package com.example.tp3;

import java.time.LocalDate;

public class TicketDaoTests {

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        TicketDao dao = new SQLiteTicketDao();

        dao.deleteAll();
        assert dao.findAll().isEmpty() : "La table doit etre vide au depart";

        SupportTicket created = dao.insert(new SupportTicket(
            "Erreur login",
            "Client Alpha",
            "Haute",
            LocalDate.now(),
            "Impossible de se connecter au portail.",
            true,
            "Nouveau"
        ));

        assert created.getId() > 0 : "ID auto-genere attendu";
        assert !dao.findAll().isEmpty() : "findAll doit retourner au moins un ticket";

        SupportTicket updated = new SupportTicket(
            created.getId(),
            "Erreur login corrigee",
            "Client Alpha",
            "Moyenne",
            created.getCreatedAt(),
            "Le client peut se reconnecter.",
            false,
            "Resolu"
        );
        dao.update(updated);

        SupportTicket reloaded = dao.findById(created.getId()).orElseThrow();
        assert reloaded.getTitle().equals("Erreur login corrigee") : "Titre non mis a jour";
        assert reloaded.getStatus().equals("Resolu") : "Statut non mis a jour";

        dao.deleteById(created.getId());
        assert dao.findById(created.getId()).isEmpty() : "Le ticket doit etre supprime";

        dao.deleteAll();
        assert dao.findAll().isEmpty() : "La table doit etre vide apres deleteAll";

        System.out.println("TicketDaoTests OK");
    }
}