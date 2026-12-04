package org.example.laminartest.repository;

import org.example.laminartest.entity.element;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface elementRepository extends JpaRepository<element, Long> {
}