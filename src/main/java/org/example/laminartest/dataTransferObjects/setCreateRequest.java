package org.example.laminartest.dataTransferObjects;

import lombok.Data;

import java.util.List;

@Data
public class setCreateRequest {
    private String name;
    private List<Long> elementIds;
    private Long segmentSetId;
}
