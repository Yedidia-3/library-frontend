package rw.moh.service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rw.moh.domain.Appointment;
import rw.moh.domain.AppointmentStatus;
import rw.moh.domain.Doctor;
import rw.moh.domain.Office;
import rw.moh.domain.Specialization;
import rw.moh.repository.AppointmentRepository;
import rw.moh.repository.DoctorRepository;
import rw.moh.repository.OfficeRepository;
import rw.moh.repository.SpecializationRepository;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired
    private SpecializationRepository specRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    // Returns null when everything is fine, otherwise the error message.
    private String checkAndCopy(Doctor target, Doctor newData) {
        if (newData.getOffice() == null || newData.getOffice().getId() == null) {
            return "A doctor must have exactly one office";
        }

        Optional<Office> office = officeRepo.findById(newData.getOffice().getId());
        if (office.isEmpty()) {
            return "Office not found";
        }

        Doctor occupant = office.get().getDoctor();
        if (occupant != null && !occupant.getId().equals(target.getId())) {
            return "Office already assigned to another doctor";
        }

        List<Specialization> specs = new ArrayList<>();
        if (newData.getSpecializations() != null) {
            for (Specialization s : newData.getSpecializations()) {
                Optional<Specialization> found = specRepo.findById(s.getId());
                if (found.isEmpty()) {
                    return "One or more specializations not found";
                }
                if (!specs.contains(found.get())) {
                    specs.add(found.get());
                }
            }
        }

        target.setFirstName(newData.getFirstName());
        target.setLastName(newData.getLastName());
        target.setDateOfBirth(newData.getDateOfBirth());
        target.setOffice(office.get());
        target.setSpecializations(specs);
        return null;
    }

    public String saveDoctor(Doctor doctor) {
        Doctor newDoctor = new Doctor();
        String error = checkAndCopy(newDoctor, doctor);
        if (error != null) {
            return error;
        }
        doctorRepo.save(newDoctor);
        return "Doctor saved successfully";
    }

    public List<Doctor> findAllDoctors() {
        return doctorRepo.findAll();
    }

    public Optional<Doctor> findDoctorById(UUID id) {
        return doctorRepo.findById(id);
    }

    public String updateDoctor(UUID id, Doctor newData) {
        Optional<Doctor> existing = doctorRepo.findById(id);
        if (existing.isEmpty()) {
            return "Doctor not found";
        }
        String error = checkAndCopy(existing.get(), newData);
        if (error != null) {
            return error;
        }
        doctorRepo.save(existing.get());
        return "Doctor updated successfully";
    }

    public String deleteDoctor(UUID id) {
        Optional<Doctor> existing = doctorRepo.findById(id);
        if (existing.isEmpty()) {
            return "Doctor not found";
        }
        if (!existing.get().getAppointments().isEmpty()) {
            return "Doctor has appointments";
        }
        doctorRepo.delete(existing.get());
        return "Doctor deleted successfully";
    }

    public List<Doctor> findBySpecializationName(String name) {
        return doctorRepo.findBySpecializationName(name);
    }

    public List<Doctor> findDoctorsWithoutOffice() {
        return doctorRepo.findDoctorsWithoutOffice();
    }

    // A1
    public String addSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctor = doctorRepo.findById(doctorId);
        if (doctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> spec = specRepo.findById(specializationId);
        if (spec.isEmpty()) {
            return "That specialization does not exist";
        }
        if (doctor.get().getSpecializations().contains(spec.get())) {
            return "The doctor already has that specialization";
        }
        doctor.get().getSpecializations().add(spec.get());
        doctorRepo.save(doctor.get());
        return "Specialization added to the doctor";
    }

    // A2
    public String removeSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> doctor = doctorRepo.findById(doctorId);
        if (doctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> spec = specRepo.findById(specializationId);
        if (spec.isEmpty()) {
            return "That specialization does not exist";
        }
        if (!doctor.get().getSpecializations().contains(spec.get())) {
            return "The doctor does not have that specialization";
        }
        doctor.get().getSpecializations().remove(spec.get());
        doctorRepo.save(doctor.get());
        return "Specialization removed from the doctor";
    }

    // A4
    public String changeOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> doctor = doctorRepo.findById(doctorId);
        if (doctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Office office = officeRepo.findByOfficeNumber(officeNumber);
        if (office == null) {
            return "The office with that office number does not exist";
        }
        if (doctorRepo.existsByOffice(office)) {
            return "That office is taken by other doctor";
        }
        doctor.get().setOffice(office);
        doctorRepo.save(doctor.get());
        return "Office changed successfully";
    }

    // D1
    public List<Appointment> findAgenda(Doctor doctor, Date date) {
        return appointmentRepo.findByDoctorAndAppointmentDateAndStatusNot(doctor, date, AppointmentStatus.CANCELLED);
    }

    // D3
    public List<Doctor> searchByName(String name) {
        return doctorRepo.searchByName(name);
    }

    // Bonus
    public List<Object[]> findWorkload(Date start, Date end) {
        return doctorRepo.findWorkload(AppointmentStatus.COMPLETED, start, end);
    }
}