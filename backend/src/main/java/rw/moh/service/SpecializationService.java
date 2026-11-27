package rw.moh.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rw.moh.domain.Specialization;
import rw.moh.repository.SpecializationRepository;

@Service
public class SpecializationService {

    @Autowired
    private SpecializationRepository specRepo;

    public String saveSpecialization(Specialization spec) {
        if (specRepo.findByName(spec.getName()) != null) {
            return "Specialization already exists";
        }
        specRepo.save(spec);
        return "Specialization saved successfully";
    }

    public List<Specialization> findAllSpecializations() {
        return specRepo.findAll();
    }

    public Optional<Specialization> findSpecializationById(UUID id) {
        return specRepo.findById(id);
    }

    public String updateSpecialization(UUID id, Specialization newData) {
        Optional<Specialization> existing = specRepo.findById(id);
        if (existing.isEmpty()) {
            return "Specialization not found";
        }
        Specialization sameName = specRepo.findByName(newData.getName());
        if (sameName != null && !sameName.getId().equals(id)) {
            return "Specialization name already used";
        }
        Specialization spec = existing.get();
        spec.setName(newData.getName());
        specRepo.save(spec);
        return "Specialization updated successfully";
    }

    public String deleteSpecialization(UUID id) {
        Optional<Specialization> existing = specRepo.findById(id);
        if (existing.isEmpty()) {
            return "Specialization not found";
        }
        if (!existing.get().getDoctors().isEmpty()) {
            return "Specialization is assigned to doctors";
        }
        specRepo.delete(existing.get());
        return "Specialization deleted successfully";
    }

    public List<Specialization> findUnusedSpecializations() {
        return specRepo.findUnusedSpecializations();
    }
}