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

import rw.moh.domain.Patient;
import rw.moh.service.PatientService;

@RestController
@RequestMapping(value = "/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientServ;

    @PostMapping(value = "/save")
    public ResponseEntity<?> save(@RequestBody Patient patient) {
        return new ResponseEntity<>(patientServ.savePatient(patient), HttpStatus.CREATED);
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(patientServ.findAllPatients(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<Patient> patient = patientServ.findPatientById(id);
        if (patient.isPresent()) {
            return new ResponseEntity<>(patient.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Patient not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Patient patient) {
        String msg = patientServ.updatePatient(id, patient);
        if (msg.equals("Patient updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = patientServ.deletePatient(id);
        if (msg.equals("Patient deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("Patient not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @GetMapping(value = "/by-last-name")
    public ResponseEntity<?> findByLastName(@RequestParam String lastName) {
        return new ResponseEntity<>(patientServ.findByLastName(lastName), HttpStatus.OK);
    }

    @GetMapping("/of-doctor/{doctorId}")
    public ResponseEntity<?> findPatientsByDoctor(@PathVariable UUID doctorId) {
        if (!patientServ.doctorExists(doctorId)) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(patientServ.findPatientsByDoctor(doctorId), HttpStatus.OK);
        }
    }

    @GetMapping("/frequent")
    public ResponseEntity<?> findFrequentPatients(@RequestParam long min) {
        return new ResponseEntity<>(patientServ.findFrequentPatients(min), HttpStatus.OK);
    }

    // D2
    @GetMapping("/{ssNumber}/upcoming")
    public ResponseEntity<?> findUpcoming(@PathVariable String ssNumber) {
        Optional<Patient> patient = patientServ.findBySsNumber(ssNumber);
        if (patient.isEmpty()) {
            return new ResponseEntity<>("That patient with that ssnumber does not exist", HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(patientServ.findUpcoming(patient.get()), HttpStatus.OK);
        }
    }
}