package org.example.laminartest.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.core.SpringVersion;

import javax.lang.model.element.Element;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "family_sets")
@Data
public class familySet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToMany
    @JoinTable(
            name = "set_elements",
            joinColumns = @JoinColumn(name = "set_id"),
            inverseJoinColumns = @JoinColumn(name = "element_id")
    )
    private Set<element> elements = new HashSet<>();
}
