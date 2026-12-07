package ma.enset.beneficiaryservice.command.aggregates;

import ma.enset.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import ma.enset.beneficiaryservice.enums.PersonType;
import ma.enset.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {
    private static final String ID = "b-1";
    private static final String RIB = "007780000123456789012345";
    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void createBeneficiaryWithValidRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Niema", "El-Achaoui", RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent(ID, "Niema", "El-Achaoui", RIB, PersonType.PHYSIQUE));
    }

    @Test
    void rejectTooShortRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Ali", "Test", "12345", PersonType.MORALE))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("RIB invalide : 12345")
                .expectNoEvents();
    }

    @Test
    void rejectRibWithInvalidKey() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Ali", "Test", "007780000123456789012399", PersonType.MORALE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void rejectMissingLastName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Niema", "", RIB, PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("Le nom du bénéficiaire est obligatoire");
    }

    @Test
    void updateBeneficiary() {
        String newRib = "011780000987654321098765";
        fixture.given(new BeneficiaryCreatedEvent(ID, "Niema", "El-Achaoui", RIB, PersonType.PHYSIQUE))
                .when(new UpdateBeneficiaryCommand(ID, "Niema", "El-Achaoui", newRib, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryUpdatedEvent(ID, "Niema", "El-Achaoui", newRib, PersonType.PHYSIQUE));
    }
}
