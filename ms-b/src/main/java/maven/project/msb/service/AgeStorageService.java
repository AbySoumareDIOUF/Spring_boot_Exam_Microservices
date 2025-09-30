package maven.project.msb.service;

import maven.project.msb.model.AgeCalculation;
import maven.project.msb.repository.AgeCalculationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AgeStorageService {

    private static final Logger log = LoggerFactory.getLogger(AgeStorageService.class);

    private final AgeCalculationRepository ageCalculationRepository;

    public AgeStorageService(AgeCalculationRepository ageCalculationRepository) {
        this.ageCalculationRepository = ageCalculationRepository;
    }

    public void storeCalculatedAge(Long personId, int age) {
        Optional<AgeCalculation> existing = ageCalculationRepository.findByPersonId(personId);

        AgeCalculation ageCalculation = existing.orElse(new AgeCalculation());
        ageCalculation.setPersonId(personId);
        ageCalculation.setAge(age);
        ageCalculation.setStatus(maven.project.msb.model.CalculationStatus.TERMINE);

        ageCalculationRepository.save(ageCalculation);
        log.info("💾 MS-B: Stored age {} for person {}", age, personId);
    }

    public Integer getCalculatedAge(Long personId) {
        return ageCalculationRepository.findByPersonId(personId)
                .map(AgeCalculation::getAge)
                .orElse(null);
    }

    public AgeCalculation getAgeCalculationDetails(Long personId) {
        return ageCalculationRepository.findByPersonId(personId).orElse(null);
    }
}