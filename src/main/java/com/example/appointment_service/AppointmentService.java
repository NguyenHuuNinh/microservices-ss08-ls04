package com.example.appointmentservice.service; // sửa theo package thực tế của bạn

import com.example.appointmentservice.dto.ApiResponseError;
import com.example.appointmentservice.dto.AppointmentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
public class AppointmentService {

    private final RestTemplate restTemplate;

    public AppointmentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Retry(name = "patientRetry", fallbackMethod = "patientFallback")
    public Object getPatientInfo(Long patientId) {
        System.out.println(">>> [" + LocalDateTime.now() + "] Đang gọi Patient-Service cho patientId = " + patientId);
        // Gọi sang patient-service (port 8081)
        String patientUrl = "http://localhost:8081/api/patients/" + patientId;
        return restTemplate.getForObject(patientUrl, String.class);
    }

    // Hàm fallback chạy khi đã thử lại đủ 3 lần mà vẫn lỗi
    public ApiResponseError patientFallback(Long patientId, Exception e) {
        System.out.println(">>> Đã thử lại đủ 3 lần nhưng vẫn thất bại! Chuyển sang Fallback.");
        return new ApiResponseError(
                "Không thể kết nối tới Patient-Service sau 3 lần thử. Vui lòng thử lại sau!",
                503,
                "Patient Service Unavailable",
                LocalDateTime.now()
        );
    }

    // Giữ nguyên hàm addAppointment & getDoctorFallback của bài trước
    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "getDoctorFallback")
    public Object addAppointment(AppointmentRequest request) {
        String doctorUrl = "http://localhost:8082/api/doctors/" + request.getDoctorId();
        String doctorInfo = restTemplate.getForObject(doctorUrl, String.class);
        return "Đặt lịch thành công cho bệnh nhân " + request.getPatientName()
                + " | Bác sĩ: " + doctorInfo
                + " | Lý do: " + request.getReason();
    }

    public ApiResponseError getDoctorFallback(AppointmentRequest request, Exception e) {
        return new ApiResponseError(
                "Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây",
                503,
                "Doctor Service Error",
                LocalDateTime.now()
        );
    }
}