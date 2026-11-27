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
import org.springframework.web.bind.annotation.RestController;

import rw.moh.domain.Specialization;
import rw.moh.service.SpecializationService;

@RestController
@RequestMapping(value = "/api/specializations")
public class SpecializationController {

    @Autowired
    private SpecializationService specServ;

    @PostMapping(value = "/save")
    public ResponseEntity<?> save(@RequestBody Specialization spec) {
        String msg = specServ.saveSpecialization(spec);
        if (msg.equals("Specialization saved successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(specServ.findAllSpecializations(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<Specialization> spec = specServ.findSpecializationById(id);
        if (spec.isPresent()) {
            return new ResponseEntity<>(spec.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Specialization not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Specialization spec) {
        String msg = specServ.updateSpecialization(id, spec);
        if (msg.equals("Specialization updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("Specialization not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = specServ.deleteSpecialization(id);
        if (msg.equals("Specialization deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("Specialization not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @GetMapping("/unused")
    public ResponseEntity<?> findUnusedSpecializations() {
        return new ResponseEntity<>(specServ.findUnusedSpecializations(), HttpStatus.OK);
    }
}