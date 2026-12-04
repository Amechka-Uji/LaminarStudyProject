package org.example.laminartest.dataTransferObjects;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class laminarErrorResponse {
    private String error;
    private Long conflictingSetId;
    private List<setDataTransferObjects> missingSets;
}