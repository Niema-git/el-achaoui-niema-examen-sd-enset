package ma.enset.beneficiaryservice.query.tools;

import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.queries.SearchBeneficiariesQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BeneficiaryTools {
    private final QueryGateway queryGateway;

    public BeneficiaryTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste de tous les bénéficiaires (id, prénom, nom, RIB, type PHYSIQUE ou MORALE)")
    public List<Beneficiary> getAllBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class)).join();
    }

    @Tool(description = "Retourne un bénéficiaire à partir de son identifiant")
    public Beneficiary getBeneficiaryById(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(Beneficiary.class)).join();
    }

    @Tool(description = "Recherche les bénéficiaires par prénom, nom ou nom complet et retourne leur identifiant")
    public List<Beneficiary> searchBeneficiaries(@ToolParam(description = "Prénom, nom ou nom complet du bénéficiaire") String keyword) {
        return queryGateway.query(new SearchBeneficiariesQuery(keyword), ResponseTypes.multipleInstancesOf(Beneficiary.class)).join();
    }
}
