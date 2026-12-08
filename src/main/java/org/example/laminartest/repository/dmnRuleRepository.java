package org.example.laminartest.repository;

import org.example.laminartest.entity.dmnRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface dmnRuleRepository extends JpaRepository<dmnRule, Long> {
    List<dmnRule> findByIsEnabledTrue();
}
