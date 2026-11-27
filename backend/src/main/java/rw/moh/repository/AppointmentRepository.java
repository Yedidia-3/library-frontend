package rw.moh.repository;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rw.moh.domain.Appointment;
import rw.moh.domain.AppointmentStatus;
import rw.moh.domain.Doctor;
import rw.moh.domain.Patient;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientId(UUID patientId);

    List<Appointment> findByDoctorId(UUID doctorId);

    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(Date start, Date end);

    boolean existsByDoctorAndAppointmentDateAndStatusNot(Doctor doctor, Date appointmentDate, AppointmentStatus status);

    // B3 - DERIVED (same check, but ignores the appointment being rescheduled)
    boolean existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(Doctor doctor, Date appointmentDate,
            AppointmentStatus status, UUID id);

    // D1 - DERIVED
    List<Appointment> findByDoctorAndAppointmentDateAndStatusNot(Doctor doctor, Date appointmentDate, AppointmentStatus status);

    // D2 - DERIVED
    List<Appointment> findByPatientAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            Patient patient, Date date, List<AppointmentStatus> statuses);

    // D4 - DERIVED countBy
    long countByAppointmentDate(Date appointmentDate);

    long countByStatus(AppointmentStatus status);

    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status")
    List<Object[]> countAppointmentByStatus();

    @Modifying
    @Query("UPDATE Appointment a SET a.status = :status WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status <> :completed")
    int cancelAppointmentsByDoctorAndDate(@Param("doctorId") UUID doctorId, @Param("date") Date date,
            @Param("status") AppointmentStatus status, @Param("completed") AppointmentStatus completed);

    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.status = :status AND a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("status") AppointmentStatus status, @Param("date") Date date);
}