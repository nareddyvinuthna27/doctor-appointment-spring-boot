package com.vinni.medisync.service;

import com.vinni.medisync.dto.AppointmentRequest;
import com.vinni.medisync.model.Appointment;
import com.vinni.medisync.model.Doctor;
import com.vinni.medisync.model.User;
import com.vinni.medisync.repository.AppointmentRepository;
import com.vinni.medisync.repository.DoctorRepository;
import com.vinni.medisync.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepo;
    private final DoctorRepository doctorRepo;
    private final UserRepository userRepo;

    public AppointmentService(AppointmentRepository appointmentRepo,
                              DoctorRepository doctorRepo,
                              UserRepository userRepo) {
        this.appointmentRepo = appointmentRepo;
        this.doctorRepo = doctorRepo;
        this.userRepo = userRepo;
    }

    public Appointment bookAppointment(String patientEmail, AppointmentRequest req) {
        User patient = userRepo.findByEmail(patientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        Doctor doctor = doctorRepo.findById(req.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        if (appointmentRepo.existsByDoctorIdAndAppointmentDateAndTimeSlot(
                doctor.getId(), req.appointmentDate(), req.timeSlot())) {
            throw new IllegalArgumentException("Selected time slot is already booked");
        }

        Appointment appt = new Appointment();
        appt.setDoctor(doctor);
        appt.setPatient(patient);
        appt.setAppointmentDate(req.appointmentDate());
        appt.setTimeSlot(req.timeSlot());
        appt.setStatus("BOOKED");
        return appointmentRepo.save(appt);
    }

    public List<Appointment> getAppointmentsForPatient(String email) {
        User patient = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return appointmentRepo.findByPatientId(patient.getId());
    }

    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        appt.setStatus("CANCELLED");
        return appointmentRepo.save(appt);
    }
}
