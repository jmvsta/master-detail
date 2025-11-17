package com.jmvstv_v.master_detail.repository;

import com.jmvstv_v.master_detail.entity.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpecificationRepository extends JpaRepository<Specification, Long> {
}

