// modules/company/repo/CompanyInfoRepository.java
package com.example.admin.modules.company.repo;

import com.example.admin.modules.company.entity.CompanyInfo;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface CompanyInfoRepository extends JpaRepository<CompanyInfo, Integer> {
    @Query("select c from CompanyInfo c where c.is_active = true and c.is_deleted = false and c.section in :sections")
    List<CompanyInfo> findBySections(@Param("sections") List<String> sections);

    @Query("select c from CompanyInfo c where c.is_active = true and c.is_deleted = false and c.section in :sections and (:platform is null or c.platform is null or c.platform = :platform) and (c.lang is null or c.lang = :lang)")
    List<CompanyInfo> findActiveBySectionsAndLangAndPlatform(@Param("sections") List<String> sections,
                                                             @Param("lang") String lang,
                                                             @Param("platform") String platform);

    @Query("select c from CompanyInfo c where c.is_active = true and c.is_deleted = false and c.section = :section and (c.lang is null or c.lang = :lang) and (:platform is null or c.platform is null or c.platform = :platform)")
    Optional<CompanyInfo> findActiveBySectionAndLang(@Param("section") String section,
                                                     @Param("lang") String lang,
                                                     @Param("platform") String platform);

    Optional<CompanyInfo> findBySectionAndLangAndPlatform(String section, String lang, String platform);
}
