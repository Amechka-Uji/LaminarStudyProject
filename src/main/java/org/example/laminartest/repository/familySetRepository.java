package org.example.laminartest.repository;

import org.example.laminartest.entity.SegmentSet;
import org.example.laminartest.entity.familySet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface familySetRepository extends JpaRepository<familySet, Long> {
    List<familySet> findBySegmentSetId(Long segmentSetId);
}