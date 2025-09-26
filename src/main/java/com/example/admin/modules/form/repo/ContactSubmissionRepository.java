// modules/form/repo/ContactSubmissionRepository.java
package com.example.admin.modules.form.repo;

import com.example.admin.modules.form.entity.ContactSubmission;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface ContactSubmissionRepository extends JpaRepository<ContactSubmission, Integer> {
    Page<ContactSubmission> findAllByStatus(String status, Pageable pageable);
    java.util.List<ContactSubmission> findByEmail(String email, Sort sort);
}
