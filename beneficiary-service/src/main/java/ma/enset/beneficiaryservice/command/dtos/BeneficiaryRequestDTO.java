package ma.enset.beneficiaryservice.command.dtos;

import ma.enset.beneficiaryservice.enums.PersonType;

public record BeneficiaryRequestDTO(String firstName, String lastName, String rib, PersonType type) {
}
