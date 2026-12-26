package com.project.civic.repository;

import com.project.civic.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Optional<Complaint> findByReferenceCode(String referenceCode);

    @Query("select c from Complaint c where c.user.id = :uid " +
           "and (:q is null or lower(c.referenceCode) like :q or lower(c.title) like :q) " +
           "order by c.createdAt desc, c.id desc")
    List<Complaint> searchMine(@Param("uid") Long uid, @Param("q") String q);

    @Query("select c from Complaint c join c.user u where " +
           "(:status is null or c.status = :status) and (:category is null or c.category = :category) and " +
           "(:q is null or lower(c.referenceCode) like :q or lower(c.title) like :q " +
           " or lower(u.name) like :q or lower(c.locationText) like :q) " +
           "order by c.createdAt desc, c.id desc")
    List<Complaint> searchAll(@Param("status") Status status, @Param("category") Category category, @Param("q") String q);

    @Query("select c.status, count(c) from Complaint c group by c.status")
    List<Object[]> countByStatus();

    @Query("select c.status, count(c) from Complaint c where c.user.id = :uid group by c.status")
    List<Object[]> countByStatusForUser(@Param("uid") Long uid);

    @Query("select c.category, count(c) from Complaint c group by c.category")
    List<Object[]> countByCategory();

    List<Complaint> findByCreatedAtAfter(LocalDateTime since);
}
