package org.example.laminartest.exceptionHandler;

import org.example.laminartest.dataTransferObjects.setDataTransferObjects;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class laminarViolationException extends RuntimeException {

    private final Long conflictingSetId;
    private final List<setDataTransferObjects> missingSets;

    public laminarViolationException(String message, Long conflictingSetId, List<setDataTransferObjects> missingSets) {
        super(message);
        this.conflictingSetId = conflictingSetId;
        this.missingSets = missingSets;
    }
}