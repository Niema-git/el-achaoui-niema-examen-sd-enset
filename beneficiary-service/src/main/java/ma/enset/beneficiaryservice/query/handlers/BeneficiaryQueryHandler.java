package ma.enset.beneficiaryservice.query.handlers;

import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeneficiaryQueryHandler {
    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryQueryHandler(BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @QueryHandler
    public List<Beneficiary> on(GetAllBeneficiariesQuery query) {
        return beneficiaryRepository.findAll();
    }

    @QueryHandler
    public Beneficiary on(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Beneficiary> on(SearchBeneficiariesQuery query) {
        return beneficiaryRepository.findByLastNameContainsIgnoreCase(query.getKeyword());
    }
}
