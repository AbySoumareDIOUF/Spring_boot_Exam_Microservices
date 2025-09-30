package maven.project.msb.controller;

import maven.project.msb.model.AgeCalculation;
import maven.project.msb.service.AgeStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ages")
public class AgeController {

    private final AgeStorageService ageStorageService;

    public AgeController(AgeStorageService ageStorageService) {
        this.ageStorageService = ageStorageService;
    }

    @GetMapping("/{personId}")
    public ResponseEntity<Map<String, Object>> getAge(@PathVariable Long personId) {
        Integer age = ageStorageService.getCalculatedAge(personId);
        if (age != null && age >= 0) {
            Map<String, Object> response = new HashMap<>();
            response.put("personId", personId);
            response.put("age", age);
            response.put("status", "TERMINE");
            return ResponseEntity.ok(response);
        } else {
            AgeCalculation details = ageStorageService.getAgeCalculationDetails(personId);
            if (details != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("personId", personId);
                response.put("status", details.getStatus().name());
                response.put("errorMessage", details.getErrorMessage());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
        }
    }

    @GetMapping("/{personId}/details")
    public ResponseEntity<AgeCalculation> getAgeDetails(@PathVariable Long personId) {
        AgeCalculation details = ageStorageService.getAgeCalculationDetails(personId);
        return details != null ? ResponseEntity.ok(details) : ResponseEntity.notFound().build();
    }
}