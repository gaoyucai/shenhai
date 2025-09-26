// modules/company/entity/TeamMember.java
package com.example.admin.modules.company.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity @Table(name="team_members")
public class TeamMember {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,length=100) private String name;
    private String position;
    @Column(columnDefinition="TEXT") private String bio;
    private String avatar_url;
    private String email;
    private String linkedin_url;
    private Integer sort_order = 0;
    private Boolean is_active = true;
    private Boolean is_deleted = false;
    @Version private Long version;
    private Timestamp created_at; private Timestamp updated_at;
}
