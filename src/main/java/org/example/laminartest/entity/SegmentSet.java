package org.example.laminartest.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "segment_sets")
@Data
public class SegmentSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
}
