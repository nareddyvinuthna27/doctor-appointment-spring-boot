package com.vinni.medisync.service;

import com.vinni.medisync.dto.AuthRequest;
import com.vinni.medisync.dto.RegisterRequest;
import com.vinni.medisync.model.Doctor;
import com.vinni.medisync.model.Role;
import com.vinni.medisync.model.User;
import com.vinni.medisync.repository.DoctorRepository;
import com.vinni.medisync.repository.UserRepository;
import com.vinni.medisync.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final DoctorRepository doctorRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo, DoctorRepository doctorRepo,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.doctorRepo = doctorRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, String> register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        User saved = userRepo.save(user);

        if (req.role() == Role.DOCTOR) {
            Doctor doctor = new Doctor();
            doctor.setUser(saved);
            doctor.setSpecialization(req.specialization() != null ? req.specialization() : "General");
            doctor.setDepartment(req.department() != null ? req.department() : "OPD");
            doctorRepo.save(doctor);
        }

        String token = jwtUtil.generateToken(saved.getEmail(), saved.getRole().name());
        return Map.of("token", token, "role", saved.getRole().name());
    }

    public Map<String, String> login(AuthRequest req) {
        User user = userRepo.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return Map.of("token", token, "role", user.getRole().name());
    }
}
