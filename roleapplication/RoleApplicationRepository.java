package com.testingSecurity.beCareful.roleapplication;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RoleApplicationRepository extends JpaRepository<RoleApplication, String> {

    boolean existsByEmailIgnoreCaseAndStatus(String email, RoleApplicationStatus status);

    @Query("""
            select a from RoleApplication a
            where (:status is null or a.status = :status)
              and (:desiredRole is null or a.desiredRole = :desiredRole)
              and (:fromDate is null or a.createdDate >= :fromDate)
              and (:toDate is null or a.createdDate <= :toDate)
            order by a.createdDate desc
            """)
    List<RoleApplication> search(
            @Param("status") RoleApplicationStatus status,
            @Param("desiredRole") RoleApplicationDesiredRole desiredRole,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    Optional<RoleApplication> findTopByApplicantUserIdOrderByCreatedDateDesc(String applicantUserId);

    Optional<RoleApplication> findTopByEmailIgnoreCaseOrderByCreatedDateDesc(String email);
}
