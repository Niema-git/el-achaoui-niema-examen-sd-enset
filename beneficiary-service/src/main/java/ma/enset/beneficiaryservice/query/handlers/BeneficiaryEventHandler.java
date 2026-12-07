package ma.enset.beneficiaryservice.query.handlers;

import ma.enset.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryEventHandler {
    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryEventHandler(BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        beneficiaryRepository.save(new Beneficiary(event.getId(), event.getFirstName(),
                event.getLastName(), event.getRib(), event.getType()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        Beneficiary beneficiary = beneficiaryRepository.findById(event.getId()).orElseThrow();
        beneficiary.setFirstName(event.getFirstName());
        beneficiary.setLastName(event.getLastName());
        beneficiary.setRib(event.getRib());
        beneficiary.setType(event.getType());
        beneficiaryRepository.save(beneficiary);
    }
}
