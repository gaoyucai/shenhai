// modules/form/repo/QuoteRequestRepository.java
package com.example.admin.modules.form.repo;

import com.example.admin.modules.form.entity.QuoteRequest;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import org.springframework.data.repository.query.Param;

public interface QuoteRequestRepository extends JpaRepository<QuoteRequest, Integer> {
    @Query("select q from QuoteRequest q where (:status is null or q.status = :status) order by q.created_at desc")
    Page<QuoteRequest> pageByStatus(@Param("status") String status, Pageable pageable);
    java.util.List<QuoteRequest> findByEmail(String email, Sort sort);
}
