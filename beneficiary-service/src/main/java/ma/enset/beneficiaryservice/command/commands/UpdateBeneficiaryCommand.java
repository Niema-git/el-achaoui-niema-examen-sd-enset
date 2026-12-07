package ma.enset.beneficiaryservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor @NoArgsConstructor
public class UpdateBeneficiaryCommand {
    @TargetAggregateIdentifier
    private String id;
    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;
}
