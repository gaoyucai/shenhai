// modules/i18n/repo/StaticTranslationRepository.java
package com.example.admin.modules.i18n.repo;

import com.example.admin.modules.i18n.entity.StaticTranslation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.*;

public interface StaticTranslationRepository extends JpaRepository<StaticTranslation, Integer>, JpaSpecificationExecutor<StaticTranslation> {
    @Query("select s from StaticTranslation s where s.is_deleted = false and s.isActive = true and s.languageCode = :lang and (:platform is null or s.platform = :platform)")
    List<StaticTranslation> findActiveByLangAndPlatform(@Param("lang") String lang, @Param("platform") String platform);

    @Query("select s from StaticTranslation s where s.is_deleted = false and s.isActive = true and s.languageCode = :lang and (:context is null or s.context = :context) and (:platform is null or s.platform = :platform)")
    List<StaticTranslation> findActiveByLangContextPlatform(@Param("lang") String lang,
                                                            @Param("context") String context,
                                                            @Param("platform") String platform);

    List<StaticTranslation> findByLanguageCode(String languageCode);
}
