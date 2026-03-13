package com.example.tp3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.List;

public class TicketPersistenceService {

    private final TicketDao dao;
    private final ObservableList<SupportTicket> tickets = FXCollections.observableArrayList();

    public TicketPersistenceService() {
        this(new SQLiteTicketDao());
    }

    public TicketPersistenceService(TicketDao dao) {
        this.dao = dao;
        refresh();
    }

    public ObservableList<SupportTicket> getTickets() {
        return tickets;
    }

    public void refresh() {
        tickets.setAll(dao.findAll());
    }

    public SupportTicket createTicket(SupportTicket ticket) {
        validate(ticket);
        SupportTicket created = dao.insert(ticket);
        refresh();
        return created;
    }

    public void updateTicket(SupportTicket ticket) {
        if (ticket.getId() <= 0) {
            throw new IllegalArgumentException("Ticket sans id impossible a mettre a jour");
        }
        validate(ticket);
        dao.update(ticket);
        refresh();
    }

    public void deleteTicket(long id) {
        dao.deleteById(id);
        refresh();
    }

    public void deleteAllTickets() {
        dao.deleteAll();
        refresh();
    }

    public List<SupportTicket> search(String keyword) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        if (safeKeyword.isEmpty()) {
            return dao.findAll();
        }
        return dao.searchByTitleOrCustomer(safeKeyword);
    }

    private void validate(SupportTicket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket null");
        }
        if (isBlank(ticket.getTitle())) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        if (isBlank(ticket.getCustomerName())) {
            throw new IllegalArgumentException("Le nom client est obligatoire");
        }
        if (isBlank(ticket.getPriority())) {
            throw new IllegalArgumentException("La priorite est obligatoire");
        }
        if (ticket.getCreatedAt() == null) {
            throw new IllegalArgumentException("La date est obligatoire");
        }
        if (isBlank(ticket.getDescription())) {
            throw new IllegalArgumentException("La description est obligatoire");
        }
        if (isBlank(ticket.getStatus())) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}