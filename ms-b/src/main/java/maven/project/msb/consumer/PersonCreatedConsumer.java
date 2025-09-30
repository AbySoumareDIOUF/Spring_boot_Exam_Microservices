package maven.project.msb.consumer;

import maven.project.msb.service.AgeCalculationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PersonCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(PersonCreatedConsumer.class);

    private final AgeCalculationService ageCalculationService;

    public PersonCreatedConsumer(AgeCalculationService ageCalculationService) {
        this.ageCalculationService = ageCalculationService;
    }

    @KafkaListener(topics = "person-created", groupId = "ms-b")
    public void consume(Map<String, Object> event) {
        try {
            // L'ID est maintenant un Long
            Long personId = ((Number) event.get("id")).longValue();
            log.info("📨 MS-B: Received person created event");
            log.info("   Person ID: {}", personId);
            log.info("   Name: {} {}", event.get("firstName"), event.get("lastName"));
            log.info("   Birth Date: {}", event.get("birthDate"));

            ageCalculationService.calculateAndPublishAge(event);
        } catch (Exception e) {
            log.error("❌ MS-B: Error processing person created event", e);
        }
    }
}