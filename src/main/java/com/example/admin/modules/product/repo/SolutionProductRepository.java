// modules/product/repo/SolutionProductRepository.java
package com.example.admin.modules.product.repo;

import com.example.admin.modules.product.entity.SolutionProduct;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface SolutionProductRepository extends JpaRepository<SolutionProduct, Integer> {
    @Query("select sp.product_id from SolutionProduct sp where sp.solution_id = :sid order by sp.sort_order asc, sp.id asc")
    List<Integer> findProductIdsBySolutionId(@Param("sid") Integer solutionId);

    @Modifying
    @Query("delete from SolutionProduct sp where sp.solution_id = :sid")
    void deleteBySolutionId(@Param("sid") Integer solutionId);
}
