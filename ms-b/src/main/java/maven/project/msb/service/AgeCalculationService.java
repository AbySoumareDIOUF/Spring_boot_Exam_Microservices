package maven.project.msb.service;

import maven.project.msb.model.AgeCalculation;
import maven.project.msb.model.CalculationStatus;
import maven.project.msb.repository.AgeCalculationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class AgeCalculationService {

    private static final Logger log = LoggerFactory.getLogger(AgeCalculationService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private final AgeCalculationRepository ageCalculationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AgeCalculationService(AgeCalculationRepository ageCalculationRepository,
                                 KafkaTemplate<String, Object> kafkaTemplate) {
        this.ageCalculationRepository = ageCalculationRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void calculateAndPublishAge(Map<String, Object> personEvent) {
        // L'ID est maintenant un Long
        Long personId = ((Number) personEvent.get("id")).longValue();
        log.info("🔍 MS-B: Starting age calculation for person: {}", personId);

        // Créer une entrée en base de données
        AgeCalculation ageCalculation = new AgeCalculation();
        ageCalculation.setPersonId(personId);
        ageCalculation.setStatus(CalculationStatus.EN_ATTENTE);

        try {
            ageCalculation = ageCalculationRepository.save(ageCalculation);

            // Calcul de l'âge
            LocalDate birthDate = LocalDate.parse((String) personEvent.get("birthDate"), DATE_FORMATTER);
            int age = calculateAge(birthDate);

            // Mettre à jour l'entité
            ageCalculation.setAge(age);
            ageCalculation.setStatus(CalculationStatus.TERMINE);
            ageCalculationRepository.save(ageCalculation);

            // Publier l'événement de calcul d'âge
            Map<String, Object> ageEvent = new HashMap<>();
            ageEvent.put("personId", personId);  // Long au lieu de String
            ageEvent.put("age", age);
            ageEvent.put("status", "TERMINE");

            kafkaTemplate.send("age-calculated", String.valueOf(personId), ageEvent);
            log.info("✅ MS-B: Age calculated and stored for person {}: {} years", personId, age);

        } catch (Exception e) {
            log.error("❌ MS-B: Error calculating age for person {}", personId, e);

            // Mettre à jour l'entité avec le statut d'échec
            ageCalculation.setStatus(CalculationStatus.ECHEC);
            ageCalculation.setErrorMessage(e.getMessage());
            ageCalculationRepository.save(ageCalculation);

            // Publier un événement d'échec
            Map<String, Object> ageEvent = new HashMap<>();
            ageEvent.put("personId", personId);  // Long au lieu de String
            ageEvent.put("age", -1);
            ageEvent.put("status", "ECHEC");
            ageEvent.put("errorMessage", e.getMessage());

            kafkaTemplate.send("age-calculated", String.valueOf(personId), ageEvent);
        }
    }

    private int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}