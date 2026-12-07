package ma.enset.transferservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class GetTransfersByBeneficiaryQuery {
    private String beneficiaryId;
}
