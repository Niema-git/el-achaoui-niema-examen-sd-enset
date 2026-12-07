package ma.enset.beneficiaryservice.command.aggregates;

import ma.enset.beneficiaryservice.command.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.command.commands.UpdateBeneficiaryCommand;
import ma.enset.beneficiaryservice.enums.PersonType;
import ma.enset.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;

    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command.getLastName(), command.getRib(), command.getType());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(command.getId(), command.getFirstName(),
                command.getLastName(), command.getRib(), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.firstName = event.getFirstName();
        this.lastName = event.getLastName();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        validate(command.getLastName(), command.getRib(), command.getType());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(command.getId(), command.getFirstName(),
                command.getLastName(), command.getRib(), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        this.firstName = event.getFirstName();
        this.lastName = event.getLastName();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    private void validate(String lastName, String rib, PersonType type) {
        if (lastName == null || lastName.isBlank())
            throw new IllegalArgumentException("Le nom du bénéficiaire est obligatoire");
        if (type == null)
            throw new IllegalArgumentException("Le type de personne est obligatoire (PHYSIQUE ou MORALE)");
        if (!isRibValid(rib))
            throw new IllegalArgumentException("RIB invalide : " + rib);
    }

    private boolean isRibValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) return false;
        int checkKey = Integer.parseInt(rib.substring(22));
        return checkKey >= 1 && checkKey <= 97;
    }
}
