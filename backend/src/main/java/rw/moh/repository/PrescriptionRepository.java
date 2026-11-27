package rw.moh.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.moh.domain.Appointment;
import rw.moh.domain.Prescription;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    // C2 - DERIVED
    List<Prescription> findByAppointment(Appointment appointment);

    // C4 - DERIVED (used to block deleting an appointment that has prescriptions)
    boolean existsByAppointment(Appointment appointment);

    // C3 - JPQL
    @Query("SELECT p FROM Prescription p WHERE p.appointment.patient.ssNumber = :ss ORDER BY p.issuedDate DESC")
    List<Prescription> findByPatientSsNumber(@Param("ss") String ssNumber);

    // Bonus - JPQL
    @Query("SELECT p.medicineName, COUNT(p) FROM Prescription p GROUP BY p.medicineName ORDER BY COUNT(p) DESC")
    List<Object[]> findTopMedicines();
}