package rw.moh.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rw.moh.domain.Appointment;
import rw.moh.domain.AppointmentStatus;
import rw.moh.domain.Prescription;
import rw.moh.repository.AppointmentRepository;
import rw.moh.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    // C1
    public String savePrescription(UUID appointmentId, Prescription prescription) {
        Optional<Appointment> appointment = appointmentRepo.findById(appointmentId);
        if (appointment.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        if (appointment.get().getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }
        prescription.setAppointment(appointment.get());
        prescription.setIssuedDate(LocalDate.now());
        prescriptionRepo.save(prescription);
        return "Prescription saved successfully";
    }

    public List<Prescription> findAllPrescriptions() {
        return prescriptionRepo.findAll();
    }

    public Optional<Appointment> findAppointmentById(UUID appointmentId) {
        return appointmentRepo.findById(appointmentId);
    }

    // C2
    public List<Prescription> findByAppointment(Appointment appointment) {
        return prescriptionRepo.findByAppointment(appointment);
    }

    // C3
    public List<Prescription> findByPatientSsNumber(String ssNumber) {
        return prescriptionRepo.findByPatientSsNumber(ssNumber);
    }

    // C4
    public String updatePrescription(UUID id, Prescription newData) {
        Optional<Prescription> existing = prescriptionRepo.findById(id);
        if (existing.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        Prescription prescription = existing.get();
        prescription.setMedicineName(newData.getMedicineName());
        prescription.setDosage(newData.getDosage());
        prescription.setDurationDays(newData.getDurationDays());
        prescriptionRepo.save(prescription);
        return "Prescription updated successfully";
    }

    // C4
    public String deletePrescription(UUID id) {
        Optional<Prescription> existing = prescriptionRepo.findById(id);
        if (existing.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepo.delete(existing.get());
        return "Prescription deleted successfully";
    }

    // Bonus
    public List<Object[]> findTopMedicines() {
        return prescriptionRepo.findTopMedicines();
    }
}