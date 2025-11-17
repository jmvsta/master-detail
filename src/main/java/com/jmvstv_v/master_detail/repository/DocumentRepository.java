package com.jmvstv_v.master_detail.repository;

import com.jmvstv_v.master_detail.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    Optional<Document> findByNumber(String number);

    @Query("SELECT COUNT(d) > 0 FROM Document d WHERE d.number = :number AND (:id IS NULL OR d.id != :id)")
    boolean existsByNumberAndIdNot(@Param("number") String number, @Param("id") Long id);
}

