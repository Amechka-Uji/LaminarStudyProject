package org.example.laminartest.repository;

import org.example.laminartest.entity.SegmentSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SegmentSetRepository extends JpaRepository<SegmentSet, Long> {

}
