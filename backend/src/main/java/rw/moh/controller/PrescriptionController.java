package rw.moh.controller;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rw.moh.domain.Appointment;
import rw.moh.domain.Prescription;
import rw.moh.service.PrescriptionService;

@RestController
@RequestMapping(value = "/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionServ;

    // C1
    @PostMapping(value = "/save")
    public ResponseEntity<?> save(@RequestParam UUID appointmentId, @RequestBody Prescription prescription) {
        String msg = prescriptionServ.savePrescription(appointmentId, prescription);
        if (msg.equals("Prescription saved successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.CREATED);
        } else if (msg.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(prescriptionServ.findAllPrescriptions(), HttpStatus.OK);
    }

    // C2
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> findByAppointment(@PathVariable UUID appointmentId) {
        Optional<Appointment> appointment = prescriptionServ.findAppointmentById(appointmentId);
        if (appointment.isEmpty()) {
            return new ResponseEntity<>("The appointment with that id does not exist", HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(prescriptionServ.findByAppointment(appointment.get()), HttpStatus.OK);
        }
    }

    // C3
    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<?> findByPatient(@PathVariable String ssNumber) {
        return new ResponseEntity<>(prescriptionServ.findByPatientSsNumber(ssNumber), HttpStatus.OK);
    }

    // C4
    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Prescription prescription) {
        String msg = prescriptionServ.updatePrescription(id, prescription);
        if (msg.equals("Prescription updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // C4
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = prescriptionServ.deletePrescription(id);
        if (msg.equals("Prescription deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    // Bonus
    @GetMapping("/stats/top-medicines")
    public ResponseEntity<?> findTopMedicines() {
        return new ResponseEntity<>(prescriptionServ.findTopMedicines(), HttpStatus.OK);
    }
}