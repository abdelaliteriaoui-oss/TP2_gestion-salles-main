package com.example;

import com.example.model.Reservation;
import com.example.model.Salle;
import com.example.model.Utilisateur;
import com.example.service.ReservationService;
import com.example.service.SalleService;
import com.example.service.UtilisateurService;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class App {

    public static void main(String[] args) {
        System.out.println("=== Démarrage de l'application Gestion des Salles ===\n");

        // Création de l'EntityManagerFactory (une seule fois)
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("gestion-salles");

        // Création des services
        UtilisateurService utilisateurService = new UtilisateurService(emf);
        SalleService salleService = new SalleService(emf);
        ReservationService reservationService = new ReservationService(emf);

        try {
            // ====================== TEST CRUD UTILISATEUR ======================
            System.out.println("=== Test CRUD Utilisateur ===");
            testCrudUtilisateur(utilisateurService);

            // ====================== TEST CRUD SALLE ======================
            System.out.println("\n=== Test CRUD Salle ===");
            testCrudSalle(salleService);

            // ====================== TEST RESERVATION ======================
            System.out.println("\n\n=== TEST RESERVATION ===");
            testReservation(utilisateurService, salleService, reservationService);

        } catch (Exception e) {
            System.err.println("Erreur pendant l'exécution : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Fermeture de l'EntityManagerFactory à la toute fin
            if (emf != null && emf.isOpen()) {
                emf.close();
                System.out.println("\nEntityManagerFactory fermé correctement.");
            }
        }

        System.out.println("\n=== Fin de l'application ===");
    }

    // ====================== Méthodes de test ======================

    private static void testCrudUtilisateur(UtilisateurService service) {
        System.out.println("Création d'utilisateurs...");
        Utilisateur u1 = new Utilisateur("Dupont", "Jean", "jean.dupont@example.com");
        u1.setDateNaissance(LocalDate.of(1985, 5, 15));
        u1.setTelephone("+33612345678");

        Utilisateur u2 = new Utilisateur("Martin", "Sophie", "sophie.martin@example.com");
        u2.setDateNaissance(LocalDate.of(1990, 10, 20));
        u2.setTelephone("+33687654321");

        service.save(u1);
        service.save(u2);

        System.out.println("\nLecture de tous les utilisateurs :");
        List<Utilisateur> utilisateurs = service.findAll();
        utilisateurs.forEach(System.out::println);

        System.out.println("\nRecherche par email :");
        service.findByEmail("sophie.martin@example.com").ifPresent(System.out::println);

        // Mise à jour
        service.findById(1L).ifPresent(user -> {
            user.setTelephone("+33699887766");
            service.update(user);
            System.out.println("Utilisateur mis à jour : " + user);
        });

        // Suppression
        service.deleteById(2L);
        System.out.println("Utilisateur ID=2 supprimé");

        System.out.println("\nListe finale des utilisateurs :");
        service.findAll().forEach(System.out::println);
    }

    private static void testCrudSalle(SalleService service) {
        System.out.println("Création de salles...");
        Salle s1 = new Salle("Salle A101", 30);
        s1.setDescription("Salle de réunion équipée d'un projecteur");
        s1.setEtage(1);

        Salle s2 = new Salle("Amphithéâtre B201", 150);
        s2.setDescription("Grand amphithéâtre pour conférences");
        s2.setEtage(2);

        Salle s3 = new Salle("Salle C305", 10);
        s3.setDescription("Petite salle pour entretiens");
        s3.setEtage(3);
        s3.setDisponible(false);

        service.save(s1);
        service.save(s2);
        service.save(s3);

        System.out.println("\nLecture de toutes les salles :");
        service.findAll().forEach(System.out::println);

        System.out.println("\nSalles disponibles :");
        service.findByDisponible(true).forEach(System.out::println);

        System.out.println("\nSalles avec capacité minimum 50 :");
        service.findByCapaciteMinimum(50).forEach(System.out::println);

        // Mise à jour
        service.findById(2L).ifPresent(salle -> {
            salle.setCapacite(200);
            service.update(salle);
            System.out.println("Salle mise à jour : " + salle);
        });

        service.deleteById(3L);
        System.out.println("Salle ID=3 supprimée");

        System.out.println("\nListe finale des salles :");
        service.findAll().forEach(System.out::println);
    }

    private static void testReservation(UtilisateurService userService,
                                        SalleService salleService,
                                        ReservationService reservationService) {

        Utilisateur user = userService.findById(1L).orElseThrow(() -> 
            new RuntimeException("Utilisateur non trouvé"));
        
        Salle salle = salleService.findById(1L).orElseThrow(() -> 
            new RuntimeException("Salle non trouvée"));

        LocalDateTime debut = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        LocalDateTime fin = debut.plusHours(2);

        if (reservationService.isSalleDisponible(salle.getId(), debut, fin)) {
            Reservation reservation = new Reservation(user, salle, debut, fin);
            reservation.setMotif("Réunion projet");
            reservation.setConfirme(true);

            reservationService.save(reservation);
            System.out.println("✅ Réservation créée avec succès : " + reservation);
        } else {
            System.out.println("❌ La salle n'est pas disponible sur ce créneau.");
        }
    }
}