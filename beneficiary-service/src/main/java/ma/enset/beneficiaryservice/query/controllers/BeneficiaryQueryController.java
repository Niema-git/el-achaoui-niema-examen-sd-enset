package ma.enset.beneficiaryservice.query.controllers;

import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/beneficiaries")
public class BeneficiaryQueryController {
    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<Beneficiary>> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(Beneficiary.class));
    }

    @GetMapping("/search")
    public CompletableFuture<List<Beneficiary>> search(@RequestParam(defaultValue = "") String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword), ResponseTypes.multipleInstancesOf(Beneficiary.class));
    }
}
