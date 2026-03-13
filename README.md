# TP 03 - Compte Rendu

## Architecture choisie
L'application est structuree en couches :
- UI JavaFX (`TicketPersistenceApp`) pour la saisie et l'affichage.
- Service (`TicketPersistenceService`) pour la validation et la synchronisation avec la liste observable.
- DAO (`TicketDao`, `SQLiteTicketDao`) pour toutes les operations SQL.
- Utilitaires (`DatabaseManager`, `TicketExporter`) pour l'infrastructure.

## Role du DAO
Le DAO isole les requetes SQL pour eviter de melanger la base de donnees avec la vue JavaFX.
Cette separation rend le code plus lisible, testable et evolutif.

## Fonctionnement global du CRUD
1. L'utilisateur saisit un ticket dans le formulaire.
2. L'UI construit un objet `SupportTicket`.
3. Le service valide puis delegue au DAO.
4. Le DAO persiste dans SQLite.
5. Le service recharge la liste et la TableView se met a jour.

## Difficultes rencontrees
- Gestion des conversions SQL/Java (`LocalDate` en texte ISO, `boolean` en `0/1`).
- Maintien d'une synchronisation propre entre recherche locale et liste principale.
- Validation des champs avant insertion/mise a jour.

## Ameliorations possibles
- Ajouter des tests JUnit et tests UI.
- Ajouter pagination et tri avance.
- Ajouter une vraie boite de dialogue de confirmation avant suppression.
- Ajouter import CSV et filtres multi-criteres.