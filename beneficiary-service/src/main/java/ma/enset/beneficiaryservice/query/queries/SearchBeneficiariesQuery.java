package ma.enset.beneficiaryservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class SearchBeneficiariesQuery {
    private String keyword;
}
