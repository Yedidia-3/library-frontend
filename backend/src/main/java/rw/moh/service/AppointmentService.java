package rw.moh.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rw.moh.domain.Appointment;
import rw.moh.domain.AppointmentStatus;
import rw.moh.domain.Doctor;
import rw.moh.domain.Patient;
import rw.moh.repository.AppointmentRepository;
import rw.moh.repository.DoctorRepository;
import rw.moh.repository.PatientRepository;
import rw.moh.repository.PrescriptionRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    private boolean isPast(Date date) {
        return date.toLocalDate().isBefore(LocalDate.now());
    }

    public String saveAppointment(Appointment appointment) {
        if (appointment.getPatient() == null || appointment.getPatient().getId() == null
                || appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return "Patient and doctor are required";
        }

        if (appointment.getAppointmentDate() == null) {
            return "Appointment date is required";
        }

        // B1
        if (isPast(appointment.getAppointmentDate())) {
            return "Appointment date cannot be in the past";
        }

        Optional<Patient> patient = patientRepo.findById(appointment.getPatient().getId());
        if (patient.isEmpty()) {
            return "Patient not found";
        }

        Optional<Doctor> doctor = doctorRepo.findById(appointment.getDoctor().getId());
        if (doctor.isEmpty()) {
            return "Doctor not found";
        }

        boolean alreadyBooked = appointmentRepo.existsByDoctorAndAppointmentDateAndStatusNot(
                doctor.get(), appointment.getAppointmentDate(), AppointmentStatus.CANCELLED);
        if (alreadyBooked) {
            return "Doctor is already booked on that date";
        }

        // B1: a new appointment always starts as SCHEDULED
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setPatient(patient.get());
        appointment.setDoctor(doctor.get());
        appointmentRepo.save(appointment);
        return "Appointment saved successfully";
    }

    public List<Appointment> findAllAppointments() {
        return appointmentRepo.findAll();
    }

    public Optional<Appointment> findAppointmentById(UUID id) {
        return appointmentRepo.findById(id);
    }

    public List<Appointment> findByPatient(UUID patientId) {
        return appointmentRepo.findByPatientId(patientId);
    }

    public List<Appointment> findByDoctor(UUID doctorId) {
        return appointmentRepo.findByDoctorId(doctorId);
    }

    public String updateAppointment(UUID id, Appointment newData) {
        Optional<Appointment> existing = appointmentRepo.findById(id);
        if (existing.isEmpty()) {
            return "Appointment not found";
        }

        if (newData.getPatient() == null || newData.getPatient().getId() == null
                || newData.getDoctor() == null || newData.getDoctor().getId() == null) {
            return "Patient and doctor are required";
        }

        Optional<Patient> patient = patientRepo.findById(newData.getPatient().getId());
        if (patient.isEmpty()) {
            return "Patient not found";
        }

        Optional<Doctor> doctor = doctorRepo.findById(newData.getDoctor().getId());
        if (doctor.isEmpty()) {
            return "Doctor not found";
        }

        Appointment appointment = existing.get();
        appointment.setAppointmentDate(newData.getAppointmentDate());
        appointment.setReason(newData.getReason());
        // B2: the status is NOT changed here, only through PATCH /{id}/status
        appointment.setPatient(patient.get());
        appointment.setDoctor(doctor.get());
        appointmentRepo.save(appointment);
        return "Appointment updated successfully";
    }

    public String deleteAppointment(UUID id) {
        Optional<Appointment> existing = appointmentRepo.findById(id);
        if (existing.isEmpty()) {
            return "Appointment not found";
        }
        // C4
        if (prescriptionRepo.existsByAppointment(existing.get())) {
            return "That appointment has prescriptions, delete them first";
        }
        appointmentRepo.delete(existing.get());
        return "Appointment deleted successfully";
    }

    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepo.findByStatusOrderByAppointmentDateAsc(status);
    }

    public List<Appointment> findBetween(Date start, Date end) {
        return appointmentRepo.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Object[]> countAppointmentByStatus() {
        return appointmentRepo.countAppointmentByStatus();
    }

    @Transactional
    public String cancelAppointmentsByDoctorAndDate(UUID doctorId, Date date) {
        int cancelled = appointmentRepo.cancelAppointmentsByDoctorAndDate(
                doctorId, date, AppointmentStatus.CANCELLED, AppointmentStatus.COMPLETED);
        return cancelled + " appointments cancelled";
    }

    public Page<Appointment> findAppointmentsPage(Pageable pageable) {
        return appointmentRepo.findAll(pageable);
    }

    @Transactional
    public String deleteCancelledBefore(Date date) {
        int deleted = appointmentRepo.deleteCancelledBefore(AppointmentStatus.CANCELLED, date);
        return deleted + " appointments deleted";
    }

    // B2
    public String changeStatus(UUID id, AppointmentStatus newStatus) {
        Optional<Appointment> existing = appointmentRepo.findById(id);
        if (existing.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = existing.get();
        AppointmentStatus current = appointment.getStatus();

        boolean allowed = false;
        if (current == AppointmentStatus.SCHEDULED) {
            allowed = newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED;
        } else if (current == AppointmentStatus.CONFIRMED) {
            allowed = newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED;
        }

        if (!allowed) {
            return "Cannot change status from " + current + " to " + newStatus;
        }
        appointment.setStatus(newStatus);
        appointmentRepo.save(appointment);
        return "Appointment status updated successfully";
    }

    // B3
    public String reschedule(UUID id, Date newDate) {
        Optional<Appointment> existing = appointmentRepo.findById(id);
        if (existing.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        Appointment appointment = existing.get();
        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + appointment.getStatus() + " appointment cannot be rescheduled";
        }
        if (isPast(newDate)) {
            return "Appointment date cannot be in the past";
        }
        boolean booked = appointmentRepo.existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(
                appointment.getDoctor(), newDate, AppointmentStatus.CANCELLED, appointment.getId());
        if (booked) {
            return "Doctor is already booked on that date";
        }
        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment rescheduled successfully";
    }
}