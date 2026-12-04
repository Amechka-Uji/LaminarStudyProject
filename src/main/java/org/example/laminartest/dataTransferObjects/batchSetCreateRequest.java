package org.example.laminartest.dataTransferObjects;

import lombok.Data;
import java.util.List;

@Data
public class batchSetCreateRequest {
    private List<setCreateRequest> sets;
}