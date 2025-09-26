package com.example.admin.modules.product.repo;

import com.example.admin.modules.product.entity.SolutionI18n;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SolutionI18nRepository extends JpaRepository<SolutionI18n, Integer> {
    Optional<SolutionI18n> findBySolutionIdAndLang(Integer solutionId, String lang);
}
