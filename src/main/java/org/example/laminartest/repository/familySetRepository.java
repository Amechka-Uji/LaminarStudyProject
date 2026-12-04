package org.example.laminartest.repository;

import org.example.laminartest.entity.familySet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface familySetRepository extends JpaRepository<familySet, Long> {
}