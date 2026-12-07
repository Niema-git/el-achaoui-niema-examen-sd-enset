package ma.enset.transferservice.command.dtos;

import ma.enset.transferservice.enums.TransferType;

public record TransferRequestDTO(String beneficiaryId, String sourceRib, double amount, String description, TransferType type) {
}
