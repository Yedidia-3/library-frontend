package rw.moh.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import rw.moh.domain.Office;
import rw.moh.repository.OfficeRepository;

@Service
public class OfficeService {

    @Autowired
    private OfficeRepository officeRepo;

    public String saveOffice(Office office) {
        if (officeRepo.findByOfficeNumber(office.getOfficeNumber()) != null) {
            return "Office number already exists";
        }
        officeRepo.save(office);
        return "Office saved successfully";
    }

    public List<Office> findAllOffices() {
        return officeRepo.findAll();
    }

    public Optional<Office> findOfficeById(UUID id) {
        return officeRepo.findById(id);
    }

    public String updateOffice(UUID id, Office newData) {
        Optional<Office> existing = officeRepo.findById(id);
        if (existing.isEmpty()) {
            return "Office not found";
        }

        Office sameNumber = officeRepo.findByOfficeNumber(newData.getOfficeNumber());
        if (sameNumber != null && !sameNumber.getId().equals(id)) {
            return "Office number already used by another office";
        }

        Office office = existing.get();
        office.setName(newData.getName());
        office.setOfficeNumber(newData.getOfficeNumber());
        officeRepo.save(office);
        return "Office updated successfully";
    }

    public String deleteOffice(UUID id) {
        Optional<Office> existing = officeRepo.findById(id);
        if (existing.isEmpty()) {
            return "Office not found";
        }
        if (existing.get().getDoctor() != null) {
            return "Office is assigned to a doctor";
        }
        officeRepo.delete(existing.get());
        return "Office deleted successfully";
    }
    public String deleteOffice(int officeNumber) {
        Office existing = officeRepo.findByOfficeNumber(officeNumber);
        if (existing == null) {
            return "Office not found";
        }
        if (existing.getDoctor() != null) {
            return "Office is assigned to a doctor";
        }
        officeRepo.delete(existing);
        return "Office deleted successfully";
    }

    // Only the top row is fetched (page 0, size 1).
    public List<Object[]> findBusiestOffice() {
        return officeRepo.findBusiestOffice(PageRequest.of(0, 1));
    }

    // A3
    public List<Office> findFreeOffices() {
        return officeRepo.findFreeOffices();
    }
}