package ma.enset.transferservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.enums.TransferStatus;
import ma.enset.transferservice.enums.TransferType;

import java.util.Date;

@Getter @AllArgsConstructor @NoArgsConstructor
public class TransferCreatedEvent {
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private Date date;
    private TransferType type;
    private TransferStatus status;
}
