package org.example.laminartest.dataTransferObjects;

import lombok.Data;

@Data
public class ruleCreateRequest {
    private String name;
    private String xmlContent;
    private String namespace;
    private String modelName;
}