// modules/form/entity/ContactSubmission.java
package com.example.admin.modules.form.entity;

import lombok.Data;
import javax.persistence.*;
import java.sql.Timestamp;

@Data
@Entity @Table(name="contact_submissions", indexes={
        @Index(name="idx_email",columnList="email"),
        @Index(name="idx_status",columnList="status"),
        @Index(name="idx_created_at",columnList="created_at")
})
public class ContactSubmission {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,length=100) private String name;
    @Column(nullable=false,length=100) private String email;
    private String company; private String phone; private String subject;
    @Column(columnDefinition="TEXT", nullable=false) private String message;
    private String source="contact_form";
    @Column(length=20) private String lang;
    @Column(length=40) private String region;
    private String ip_address;
    @Column(columnDefinition="TEXT") private String user_agent;
    // tracking fields
    private String utm_source; private String utm_medium; private String utm_campaign; private String utm_term; private String utm_content;
    private String gclid; private String fbclid;
    @Column(length=512) private String landing_page; @Column(length=512) private String referrer;
    private String ga_client_id; private String ga_session_id;
    @Column(columnDefinition="ENUM('new','in_progress','replied','resolved')", nullable=false)
    private String status="new";
    private Integer assigned_to;
    @Column(columnDefinition="TEXT") private String internal_notes;
    private Timestamp created_at; private Timestamp updated_at;

    @PrePersist
    public void onCreate(){
        Timestamp now = new Timestamp(System.currentTimeMillis());
        this.created_at = now;
        this.updated_at = now;
    }

    @PreUpdate
    public void onUpdate(){
        this.updated_at = new Timestamp(System.currentTimeMillis());
    }
}
