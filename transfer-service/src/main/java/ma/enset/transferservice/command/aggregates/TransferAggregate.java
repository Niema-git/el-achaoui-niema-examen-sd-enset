package ma.enset.transferservice.command.aggregates;

import ma.enset.transferservice.command.commands.CreateTransferCommand;
import ma.enset.transferservice.command.commands.UpdateTransferStatusCommand;
import ma.enset.transferservice.enums.TransferStatus;
import ma.enset.transferservice.enums.TransferType;
import ma.enset.transferservice.events.TransferCreatedEvent;
import ma.enset.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.Date;
import java.util.Map;
import java.util.Set;

@Aggregate
public class TransferAggregate {
    private static final double MIN_AMOUNT = 100;
    private static final double SIMULATED_BALANCE = 50000;
    private static final Map<TransferStatus, Set<TransferStatus>> TRANSITIONS = Map.of(
            TransferStatus.PENDING, Set.of(TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED),
            TransferStatus.EXECUTED, Set.of(),
            TransferStatus.REJECTED, Set.of(),
            TransferStatus.CANCELED, Set.of());

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private TransferType type;
    private TransferStatus status;

    public TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank())
            throw new IllegalArgumentException("Le bénéficiaire est obligatoire");
        if (command.getSourceRib() == null || !command.getSourceRib().matches("\\d{24}"))
            throw new IllegalArgumentException("RIB du compte débité invalide");
        if (command.getType() == null)
            throw new IllegalArgumentException("Le type de virement est obligatoire (NORMAL ou INSTANTANE)");
        if (command.getAmount() <= MIN_AMOUNT)
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");
        if (!hasEnoughBalance(command.getSourceRib(), command.getAmount()))
            throw new IllegalStateException("Solde insuffisant sur le compte " + command.getSourceRib());
        AggregateLifecycle.apply(new TransferCreatedEvent(command.getId(), command.getBeneficiaryId(),
                command.getSourceRib(), command.getAmount(), command.getDescription(), new Date(),
                command.getType(), TransferStatus.PENDING));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceRib = event.getSourceRib();
        this.amount = event.getAmount();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (command.getStatus() == null)
            throw new IllegalArgumentException("Le nouvel état est obligatoire");
        if (!TRANSITIONS.get(status).contains(command.getStatus()))
            throw new IllegalStateException("Transition " + status + " -> " + command.getStatus() + " non autorisée");
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(id, status, command.getStatus()));
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.status = event.getNewStatus();
    }

    private boolean hasEnoughBalance(String rib, double amount) {
        return amount <= SIMULATED_BALANCE;
    }
}
