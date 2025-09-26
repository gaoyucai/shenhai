// modules/product/repo/SolutionRepository.java
package com.example.admin.modules.product.repo;

import com.example.admin.modules.product.entity.Solution;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface SolutionRepository extends JpaRepository<Solution, Integer>, JpaSpecificationExecutor<Solution> {
    Optional<Solution> findBySlug(String slug);

    @Query("select s from Solution s where s.is_active = true and s.is_deleted = false order by s.sort_order asc, s.id asc")
    List<Solution> findActiveOrdered();
}
