package com.example.appointmentservice.controller; // sửa theo package thực tế của bạn

import com.example.appointmentservice.dto.ApiResponseError;
import com.example.appointmentservice.dto.AppointmentRequest;
import com.example.appointmentservice.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Endpoint test Retry khi gọi Patient-Service
    @GetMapping("/patient/{id}")
    public ResponseEntity<?> checkPatient(@PathVariable Long id) {
        Object result = appointmentService.getPatientInfo(id);
        if (result instanceof ApiResponseError error) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
        }
        return ResponseEntity.ok(result);
    }

    // Endpoint bài trước (giữ nguyên)
    @PostMapping
    public ResponseEntity<?> addAppointment(@RequestBody AppointmentRequest request) {
        Object result = appointmentService.addAppointment(request);
        if (result instanceof ApiResponseError error) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
        }
        return ResponseEntity.ok(result);
    }
}