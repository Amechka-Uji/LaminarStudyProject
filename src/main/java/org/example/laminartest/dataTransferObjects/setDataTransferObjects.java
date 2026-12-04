package org.example.laminartest.dataTransferObjects;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class setDataTransferObjects {
    private Long id;
    private String name;
    private List<String> elements;
    private List<Long> elementIds;
}