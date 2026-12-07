package ma.enset.transferservice.query.handlers;

import ma.enset.transferservice.events.TransferCreatedEvent;
import ma.enset.transferservice.events.TransferStatusUpdatedEvent;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class TransferEventHandler {
    private final TransferRepository transferRepository;

    public TransferEventHandler(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        transferRepository.save(Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceRib(event.getSourceRib())
                .amount(event.getAmount())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .status(event.getStatus())
                .build());
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        Transfer transfer = transferRepository.findById(event.getId()).orElseThrow();
        transfer.setStatus(event.getNewStatus());
        transferRepository.save(transfer);
    }
}
