package rw.moh.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rw.moh.domain.Appointment;
import rw.moh.domain.AppointmentStatus;
import rw.moh.domain.Patient;
import rw.moh.repository.AppointmentRepository;
import rw.moh.repository.DoctorRepository;
import rw.moh.repository.PatientRepository;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public Patient savePatient(Patient patient) {
        return patientRepo.save(patient);
    }

    public List<Patient> findAllPatients() {
        return patientRepo.findAll();
    }

    public Optional<Patient> findPatientById(UUID id) {
        return patientRepo.findById(id);
    }

    public List<Patient> findByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    public String updatePatient(UUID id, Patient newData) {
        Optional<Patient> existing = patientRepo.findById(id);
        if (existing.isEmpty()) {
            return "Patient not found";
        }
        Patient patient = existing.get();
        patient.setFirstName(newData.getFirstName());
        patient.setLastName(newData.getLastName());
        patient.setDateOfBirth(newData.getDateOfBirth());
        patient.setSsNumber(newData.getSsNumber());
        patientRepo.save(patient);
        return "Patient updated successfully";
    }

    public String deletePatient(UUID id) {
        Optional<Patient> existing = patientRepo.findById(id);
        if (existing.isEmpty()) {
            return "Patient not found";
        }
        if (!existing.get().getAppointments().isEmpty()) {
            return "Patient has appointments";
        }
        patientRepo.delete(existing.get());
        return "Patient deleted successfully";
    }

    public boolean doctorExists(UUID doctorId) {
        return doctorRepo.existsById(doctorId);
    }

    public List<Patient> findPatientsByDoctor(UUID doctorId) {
        return patientRepo.findPatientsByDoctorId(doctorId);
    }

    public List<Patient> findFrequentPatients(long min) {
        return patientRepo.findFrequentPatients(min);
    }

    public Optional<Patient> findBySsNumber(String ssNumber) {
        return patientRepo.findBySsNumber(ssNumber);
    }

    // D2 - upcoming SCHEDULED / CONFIRMED appointments from today on
    public List<Appointment> findUpcoming(Patient patient) {
        List<AppointmentStatus> statuses = List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
        return appointmentRepo.findByPatientAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                patient, Date.valueOf(LocalDate.now()), statuses);
    }
}