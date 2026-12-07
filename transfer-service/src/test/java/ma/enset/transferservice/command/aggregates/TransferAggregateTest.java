package ma.enset.transferservice.command.aggregates;

import ma.enset.transferservice.command.commands.CreateTransferCommand;
import ma.enset.transferservice.command.commands.UpdateTransferStatusCommand;
import ma.enset.transferservice.enums.TransferStatus;
import ma.enset.transferservice.enums.TransferType;
import ma.enset.transferservice.events.TransferCreatedEvent;
import ma.enset.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.axonframework.test.matchers.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.hamcrest.Matchers.any;

class TransferAggregateTest {
    private static final String ID = "t-1";
    private static final String BENEFICIARY = "b-1";
    private static final String RIB = "007780000123456789012345";
    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private TransferCreatedEvent created() {
        return new TransferCreatedEvent(ID, BENEFICIARY, RIB, 1500, "Loyer", new Date(),
                TransferType.NORMAL, TransferStatus.PENDING);
    }

    @Test
    void createValidTransfer() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(ID, BENEFICIARY, RIB, 1500, "Loyer", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(Matchers.payloadsMatching(Matchers.exactSequenceOf(
                        Matchers.messageWithPayload(any(TransferCreatedEvent.class)),
                        Matchers.andNoMore())));
    }

    @Test
    void rejectAmountOf100() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(ID, BENEFICIARY, RIB, 100, "Test", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("Le montant doit être strictement supérieur à 100 DH")
                .expectNoEvents();
    }

    @Test
    void rejectInsufficientBalance() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(ID, BENEFICIARY, RIB, 60000, "Test", TransferType.INSTANTANE))
                .expectException(IllegalStateException.class)
                .expectExceptionMessage("Solde insuffisant sur le compte " + RIB)
                .expectNoEvents();
    }

    @Test
    void pendingToExecuted() {
        fixture.given(created())
                .when(new UpdateTransferStatusCommand(ID, TransferStatus.EXECUTED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferStatusUpdatedEvent(ID, TransferStatus.PENDING, TransferStatus.EXECUTED));
    }

    @Test
    void pendingToRejected() {
        fixture.given(created())
                .when(new UpdateTransferStatusCommand(ID, TransferStatus.REJECTED))
                .expectEvents(new TransferStatusUpdatedEvent(ID, TransferStatus.PENDING, TransferStatus.REJECTED));
    }

    @Test
    void pendingToCanceled() {
        fixture.given(created())
                .when(new UpdateTransferStatusCommand(ID, TransferStatus.CANCELED))
                .expectEvents(new TransferStatusUpdatedEvent(ID, TransferStatus.PENDING, TransferStatus.CANCELED));
    }

    @Test
    void executedIsFinal() {
        fixture.given(created(), new TransferStatusUpdatedEvent(ID, TransferStatus.PENDING, TransferStatus.EXECUTED))
                .when(new UpdateTransferStatusCommand(ID, TransferStatus.CANCELED))
                .expectException(IllegalStateException.class)
                .expectExceptionMessage("Transition EXECUTED -> CANCELED non autorisée")
                .expectNoEvents();
    }

    @Test
    void canceledIsFinal() {
        fixture.given(created(), new TransferStatusUpdatedEvent(ID, TransferStatus.PENDING, TransferStatus.CANCELED))
                .when(new UpdateTransferStatusCommand(ID, TransferStatus.EXECUTED))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }
}
