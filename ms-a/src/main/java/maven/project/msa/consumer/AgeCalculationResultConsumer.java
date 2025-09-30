package maven.project.msa.consumer;

import maven.project.msa.model.Person;
import maven.project.msa.model.PersonStatus;
import maven.project.msa.repository.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AgeCalculationResultConsumer {

    private static final Logger log = LoggerFactory.getLogger(AgeCalculationResultConsumer.class);

    private final PersonRepository personRepository;

    public AgeCalculationResultConsumer(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @KafkaListener(topics = "age-calculated", groupId = "ms-a")
    public void consume(Map<String, Object> event) {
        try {
            // L'ID est maintenant un Long
            Long personId = ((Number) event.get("personId")).longValue();
            log.info("📨 MS-A: Received age calculation result for person: {}", personId);

            personRepository.findById(personId).ifPresent(person -> {
                Object ageObj = event.get("age");
                Object statusObj = event.get("status");

                if (ageObj instanceof Integer) {
                    person.setAge((Integer) ageObj);
                } else if (ageObj instanceof Number) {
                    person.setAge(((Number) ageObj).intValue());
                }

                if (statusObj instanceof String) {
                    try {
                        person.setStatus(PersonStatus.valueOf((String) statusObj));
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid status received: {}", statusObj);
                    }
                }

                personRepository.save(person);
                log.info("✅ MS-A: Updated person {} with age {} and status {}",
                        personId, ageObj, statusObj);
            });
        } catch (Exception e) {
            log.error("❌ MS-A: Error processing age calculation event", e);
        }
    }
}