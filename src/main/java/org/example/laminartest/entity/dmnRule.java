package org.example.laminartest.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "dmn_rules")
@Data
public class dmnRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String xmlContent;

    @Column(nullable = false)
    private String namespace;

    @Column(nullable = false)
    private String modelName;

    @Column(nullable = false)
    private Boolean isEnabled = true;
}