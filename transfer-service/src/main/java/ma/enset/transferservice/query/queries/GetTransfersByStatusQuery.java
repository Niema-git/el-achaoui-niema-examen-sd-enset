package ma.enset.transferservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.enums.TransferStatus;

@Getter @AllArgsConstructor @NoArgsConstructor
public class GetTransfersByStatusQuery {
    private TransferStatus status;
}
