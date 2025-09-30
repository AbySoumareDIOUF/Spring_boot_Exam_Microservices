package maven.project.msa.controller;

import maven.project.msa.model.Person;
import maven.project.msa.model.PersonStatus;
import maven.project.msa.repository.PersonRepository;
import maven.project.msa.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/persons")
public class PersonController {

    private final PersonRepository personRepository;
    private final PersonService personService;

    public PersonController(PersonRepository personRepository, PersonService personService) {
        this.personRepository = personRepository;
        this.personService = personService;
    }

    @PostMapping
    public ResponseEntity<Person> createPerson(@RequestBody Map<String, Object> request) {
        try {
            Person person = new Person();

            person.setFirstName((String) request.get("firstName"));
            person.setLastName((String) request.get("lastName"));
            person.setAddress((String) request.get("address"));
            person.setBirthDate(LocalDate.parse((String) request.get("birthDate")));
            person.setPhone((String) request.get("phone"));
            person.setStatus(PersonStatus.EN_ATTENTE);

            Person savedPerson = personRepository.save(person);

            // Publier l'événement APRÈS la sauvegarde en base (l'ID est maintenant généré)
            personService.publishPersonCreatedEvent(savedPerson);

            return ResponseEntity.ok(savedPerson);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Person> getPerson(@PathVariable Long id) {
        return personRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}