package maven.project.msa.service;

import maven.project.msa.model.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PersonService {

    private static final Logger log = LoggerFactory.getLogger(PersonService.class);
    private static final String PERSON_CREATED_TOPIC = "person-created";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PersonService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPersonCreatedEvent(Person person) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("id", person.getId());
            event.put("firstName", person.getFirstName());
            event.put("lastName", person.getLastName());
            event.put("address", person.getAddress());
            event.put("birthDate", person.getBirthDate().toString());
            event.put("phone", person.getPhone());
            event.put("status", person.getStatus().name());

            // Utiliser l'ID Long comme clé (converti en String pour Kafka)
            kafkaTemplate.send(PERSON_CREATED_TOPIC, String.valueOf(person.getId()), event);
            log.info("✅ Event published to Kafka - Person created: {}", person.getId());

        } catch (Exception e) {
            log.error("❌ Failed to publish person created event for person: {}", person.getId(), e);
        }
    }
}