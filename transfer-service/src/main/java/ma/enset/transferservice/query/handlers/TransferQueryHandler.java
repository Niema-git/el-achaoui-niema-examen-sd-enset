package ma.enset.transferservice.query.handlers;

import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.queries.GetAllTransfersQuery;
import ma.enset.transferservice.query.queries.GetTransferByIdQuery;
import ma.enset.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.queries.GetTransfersByStatusQuery;
import ma.enset.transferservice.query.repositories.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferQueryHandler {
    private final TransferRepository transferRepository;

    public TransferQueryHandler(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @QueryHandler
    public List<Transfer> on(GetAllTransfersQuery query) {
        return transferRepository.findAll();
    }

    @QueryHandler
    public Transfer on(GetTransferByIdQuery query) {
        return transferRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByBeneficiaryQuery query) {
        return transferRepository.findByBeneficiaryId(query.getBeneficiaryId());
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByStatusQuery query) {
        return transferRepository.findByStatus(query.getStatus());
    }
}
