package rw.moh.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rw.moh.domain.Doctor;
import rw.moh.service.DoctorService;

@RestController
@RequestMapping(value = "/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorServ;

    @PostMapping(value = "/save")
    public ResponseEntity<?> save(@RequestBody Doctor doctor) {
        String msg = doctorServ.saveDoctor(doctor);
        if (msg.equals("Doctor saved successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.CREATED);
        } else if (msg.contains("not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else if (msg.equals("Office already assigned to another doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(doctorServ.findAllDoctors(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<Doctor> doctor = doctorServ.findDoctorById(id);
        if (doctor.isPresent()) {
            return new ResponseEntity<>(doctor.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Doctor not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Doctor doctor) {
        String msg = doctorServ.updateDoctor(id, doctor);
        if (msg.equals("Doctor updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.contains("not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else if (msg.equals("Office already assigned to another doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = doctorServ.deleteDoctor(id);
        if (msg.equals("Doctor deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.contains("not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @GetMapping("/by-specialization")
    public ResponseEntity<?> findBySpecialization(@RequestParam String name) {
        return new ResponseEntity<>(doctorServ.findBySpecializationName(name), HttpStatus.OK);
    }

    @GetMapping("/without-office")
    public ResponseEntity<?> findDoctorsWithoutOffice() {
        return new ResponseEntity<>(doctorServ.findDoctorsWithoutOffice(), HttpStatus.OK);
    }

    // A1
    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String msg = doctorServ.addSpecialization(doctorId, specializationId);
        if (msg.equals("Specialization added to the doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("The doctor already has that specialization")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // A2
    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String msg = doctorServ.removeSpecialization(doctorId, specializationId);
        if (msg.equals("Specialization removed from the doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("The doctor does not have that specialization")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // A4
    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<?> changeOffice(@PathVariable UUID doctorId, @RequestParam int officeNumber) {
        String msg = doctorServ.changeOffice(doctorId, officeNumber);
        if (msg.equals("Office changed successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("That office is taken by other doctor")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // D1
    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> findAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        Optional<Doctor> doctor = doctorServ.findDoctorById(doctorId);
        if (doctor.isEmpty()) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        } else {
            Date agendaDate = Date.valueOf(LocalDate.parse(date));
            return new ResponseEntity<>(doctorServ.findAgenda(doctor.get(), agendaDate), HttpStatus.OK);
        }
    }

    // D3
    @GetMapping("/search")
    public ResponseEntity<?> searchByName(@RequestParam String name) {
        return new ResponseEntity<>(doctorServ.searchByName(name), HttpStatus.OK);
    }

    // Bonus
    @GetMapping("/workload")
    public ResponseEntity<?> findWorkload(@RequestParam String start, @RequestParam String end) {
        Date startDate = Date.valueOf(LocalDate.parse(start));
        Date endDate = Date.valueOf(LocalDate.parse(end));
        return new ResponseEntity<>(doctorServ.findWorkload(startDate, endDate), HttpStatus.OK);
    }
}