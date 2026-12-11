package com.vinni.medisync.controller;

import com.vinni.medisync.model.Doctor;
import com.vinni.medisync.repository.DoctorRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepo;

    public DoctorController(DoctorRepository doctorRepo) {
        this.doctorRepo = doctorRepo;
    }

    @GetMapping
    public List<Doctor> getAllDoctors(@RequestParam(required = false) String specialization) {
        if (specialization != null && !specialization.isBlank()) {
            return doctorRepo.findBySpecializationIgnoreCase(specialization);
        }
        return doctorRepo.findAll();
    }
}
