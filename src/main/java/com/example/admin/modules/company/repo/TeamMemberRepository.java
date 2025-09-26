// modules/company/repo/TeamMemberRepository.java
package com.example.admin.modules.company.repo;

import com.example.admin.modules.company.entity.TeamMember;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Integer> {
    @Query("select t from TeamMember t where t.is_active = true order by t.sort_order asc, t.id asc")
    List<TeamMember> findActiveOrdered();
}