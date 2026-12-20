package com.example.appointment_service;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {

    private static final List<String> DOCTORS = List.of(
            "BS. Nguyễn Thị Hương - Khoa Nội",
            "BS. Trần Văn Minh - Khoa Ngoại",
            "BS. Lê Thị Mai - Nhi Khoa",
            "BS. Phạm Thu Hương - Tim Mạch"
    );

    @GetMapping("/search")
    @RateLimiter(name = "searchDoctorLimit", fallbackMethod = "searchDoctorFallback")
    public ResponseEntity> searchDoctor(
            @RequestParam(required = false, defaultValue = "") String name) {

        List<String> matched = DOCTORS.stream()
                .filter(d -> d.toLowerCase().contains(name.toLowerCase()))
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("data", matched);
        response.put("message", "Success");
        response.put("status", 200);
        return ResponseEntity.ok(response);
    }

    // Fallback chạy khi gọi quá 5 request trong 10 giây
    public ResponseEntity> searchDoctorFallback(String name, RequestNotPermitted ex) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("data", "Bạn đã gửi quá 5 request mỗi 10 giây");
        error.put("message", "Error");
        error.put("status", 429);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(error);
    }
}