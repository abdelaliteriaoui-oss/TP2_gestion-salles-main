package com.example.service;

import com.example.model.Reservation;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.List;

public class ReservationService extends AbstractCrudService<Reservation, Long> {

    public ReservationService(EntityManagerFactory emf) {
        super(emf);
    }

    /**
     * Vérifie si une salle est disponible sur un créneau donné
     */
    public boolean isSalleDisponible(Long salleId, LocalDateTime dateDebut, LocalDateTime dateFin) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COUNT(r) FROM Reservation r " +
                          "WHERE r.salle.id = :salleId " +
                          "AND r.confirme = true " +
                          "AND ((r.dateDebut < :dateFin) AND (r.dateFin > :dateDebut))";

            TypedQuery<Long> query = em.createQuery(jpql, Long.class);
            query.setParameter("salleId", salleId);
            query.setParameter("dateDebut", dateDebut);
            query.setParameter("dateFin", dateFin);

            return query.getSingleResult() == 0;
        } finally {
            em.close();
        }
    }

    /**
     * Trouve toutes les réservations d'un utilisateur
     */
    public List<Reservation> findByUtilisateur(Long utilisateurId) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                "SELECT r FROM Reservation r WHERE r.utilisateur.id = :utilisateurId", 
                Reservation.class);
            query.setParameter("utilisateurId", utilisateurId);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}