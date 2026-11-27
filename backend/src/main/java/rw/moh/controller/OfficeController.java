package rw.moh.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rw.moh.domain.Office;
import rw.moh.service.OfficeService;

@RestController
@RequestMapping(value = "/api/offices")
@CrossOrigin ("http://localhost:5173")
public class OfficeController {

    @Autowired
    private OfficeService officeServ;

    @PostMapping(value = "/save")
    public ResponseEntity<?> saveOffice(@RequestBody Office office) {
        String msg = officeServ.saveOffice(office);
        if (msg.equals("Office saved successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> findAllOffices() {
        return new ResponseEntity<>(officeServ.findAllOffices(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> findOfficeById(@PathVariable UUID id) {
        Optional<Office> office = officeServ.findOfficeById(id);
        if (office.isPresent()) {
            return new ResponseEntity<>(office.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Office not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> updateOffice(@PathVariable UUID id, @RequestBody Office office) {
        String msg = officeServ.updateOffice(id, office);
        if (msg.equals("Office updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("Office not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> deleteOffice(@PathVariable UUID id) {
        String msg = officeServ.deleteOffice(id);
        if (msg.equals("Office deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("Office not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        }
    }

    @GetMapping("/busiest")
    public ResponseEntity<?> findBusiestOffice() {
        List<Object[]> result = officeServ.findBusiestOffice();
        if (result.isEmpty()) {
            return new ResponseEntity<>("No appointments yet", HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(result.get(0), HttpStatus.OK);
        }
    }

    // A3
    @GetMapping("/free")
    public ResponseEntity<?> findFreeOffices() {
        return new ResponseEntity<>(officeServ.findFreeOffices(), HttpStatus.OK);
    }

    @DeleteMapping(value = "/delete/number/{officeNumber}")
public ResponseEntity<?> deleteOffice(@PathVariable int officeNumber) {
    String msg = officeServ.deleteOffice(officeNumber);
    if (msg.equals("Office deleted successfully")) {
        return new ResponseEntity<>(msg, HttpStatus.OK);
    } else if (msg.equals("Office not found")) {
        return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
    } else {
        return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
    }
}
}