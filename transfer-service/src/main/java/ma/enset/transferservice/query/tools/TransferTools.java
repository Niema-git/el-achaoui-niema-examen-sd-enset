package ma.enset.transferservice.query.tools;

import ma.enset.transferservice.enums.TransferStatus;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.queries.GetAllTransfersQuery;
import ma.enset.transferservice.query.queries.GetTransferByIdQuery;
import ma.enset.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransferTools {
    private final QueryGateway queryGateway;

    public TransferTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste de tous les virements (montant en DH, RIB débité, bénéficiaire, date, type, état)")
    public List<Transfer> getAllTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne un virement à partir de son identifiant")
    public Transfer getTransferById(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne les virements envoyés à un bénéficiaire donné")
    public List<Transfer> getTransfersByBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId), ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne les virements dans un état donné : PENDING, EXECUTED, REJECTED ou CANCELED")
    public List<Transfer> getTransfersByStatus(@ToolParam(description = "État du virement") String status) {
        return queryGateway.query(new GetTransfersByStatusQuery(TransferStatus.valueOf(status.toUpperCase())),
                ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }
}
