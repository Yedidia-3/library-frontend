package rw.moh.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import rw.moh.domain.Appointment;
import rw.moh.domain.AppointmentStatus;
import rw.moh.service.AppointmentService;

@RestController
@RequestMapping(value = "/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentServ;

    @PostMapping(value = "/save")
    public ResponseEntity<?> save(@RequestBody Appointment appointment) {
        String msg = appointmentServ.saveAppointment(appointment);
        if (msg.equals("Appointment saved successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.CREATED);
        } else if (msg.contains("not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else if (msg.equals("Doctor is already booked on that date")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping(value = "/all")
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(appointmentServ.findAllAppointments(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        Optional<Appointment> appointment = appointmentServ.findAppointmentById(id);
        if (appointment.isPresent()) {
            return new ResponseEntity<>(appointment.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Appointment not found", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(value = "/patient/{patientId}")
    public ResponseEntity<?> findByPatient(@PathVariable UUID patientId) {
        return new ResponseEntity<>(appointmentServ.findByPatient(patientId), HttpStatus.OK);
    }

    @GetMapping(value = "/doctor/{doctorId}")
    public ResponseEntity<?> findByDoctor(@PathVariable UUID doctorId) {
        return new ResponseEntity<>(appointmentServ.findByDoctor(doctorId), HttpStatus.OK);
    }

    @PutMapping(value = "/update/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Appointment appointment) {
        String msg = appointmentServ.updateAppointment(id, appointment);
        if (msg.equals("Appointment updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.contains("not found")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String msg = appointmentServ.deleteAppointment(id);
        if (msg.equals("Appointment deleted successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("That appointment has prescriptions, delete them first")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/by-status")
    public ResponseEntity<?> findByStatus(@RequestParam AppointmentStatus status) {
        return new ResponseEntity<>(appointmentServ.findByStatus(status), HttpStatus.OK);
    }

    @GetMapping("/between")
    public ResponseEntity<?> findBetween(@RequestParam String start, @RequestParam String end) {
        Date startDate = Date.valueOf(LocalDate.parse(start));
        Date endDate = Date.valueOf(LocalDate.parse(end));
        return new ResponseEntity<>(appointmentServ.findBetween(startDate, endDate), HttpStatus.OK);
    }

    @GetMapping("/stats/by-status")
    public ResponseEntity<?> countAppointmentByStatus() {
        return new ResponseEntity<>(appointmentServ.countAppointmentByStatus(), HttpStatus.OK);
    }

    @PatchMapping("/cancel-day")
    public ResponseEntity<?> cancelAppointmentByDoctorAndDate(@RequestParam UUID doctorId, @RequestParam String date) {
        Date appointmentDate = Date.valueOf(LocalDate.parse(date));
        String msg = appointmentServ.cancelAppointmentsByDoctorAndDate(doctorId, appointmentDate);
        return new ResponseEntity<>(msg, HttpStatus.OK);
    }

    @GetMapping("/page")
    public ResponseEntity<?> findAppointmentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "appointmentDate,desc") String sort) {
        String[] sortParams = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParams[1]);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        return new ResponseEntity<>(appointmentServ.findAppointmentsPage(pageable), HttpStatus.OK);
    }

    @DeleteMapping("/cancelled-before")
    public ResponseEntity<?> deleteCancelledBefore(@RequestParam String date) {
        Date cutoffDate = Date.valueOf(LocalDate.parse(date));
        String msg = appointmentServ.deleteCancelledBefore(cutoffDate);
        return new ResponseEntity<>(msg, HttpStatus.OK);
    }

    // B2
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable UUID id, @RequestParam AppointmentStatus status) {
        String msg = appointmentServ.changeStatus(id, status);
        if (msg.equals("Appointment status updated successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }

    // B3
    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<?> reschedule(@PathVariable UUID id, @RequestParam String newDate) {
        Date date = Date.valueOf(LocalDate.parse(newDate));
        String msg = appointmentServ.reschedule(id, date);
        if (msg.equals("Appointment rescheduled successfully")) {
            return new ResponseEntity<>(msg, HttpStatus.OK);
        } else if (msg.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(msg, HttpStatus.NOT_FOUND);
        } else if (msg.equals("Doctor is already booked on that date")) {
            return new ResponseEntity<>(msg, HttpStatus.CONFLICT);
        } else {
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
    }
}