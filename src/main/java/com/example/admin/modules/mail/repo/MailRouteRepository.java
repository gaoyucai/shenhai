package com.example.admin.modules.mail.repo;

import com.example.admin.modules.mail.entity.MailRoute;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MailRouteRepository extends JpaRepository<MailRoute, Integer>, JpaSpecificationExecutor<MailRoute> {
    List<MailRoute> findAllByRegionIgnoreCase(String region, Sort sort);
    List<MailRoute> findAllByRegionIgnoreCaseAndIsActive(String region, Boolean isActive, Sort sort);
    Page<MailRoute> findAllByIsActive(Boolean isActive, Pageable pageable);
}


