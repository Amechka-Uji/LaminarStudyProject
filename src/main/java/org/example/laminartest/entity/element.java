package org.example.laminartest.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "elements")
@Data
public class element{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String value;
}

