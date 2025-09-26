// modules/form/entity/QuoteRequest.java
package com.example.admin.modules.form.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity @Table(name="quote_requests", indexes={
        @Index(name="idx_email", columnList="email"),
        @Index(name="idx_status", columnList="status"),
        @Index(name="idx_urgency", columnList="urgency")
})
public class QuoteRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @Column(nullable=false,length=200) private String company_name;
    @Column(nullable=false,length=100) private String contact_person;
    @Column(nullable=false,length=100) private String email;
    private String phone; private String country;
    @Column(nullable=false,length=100) private String product_category;
    @Column(columnDefinition="TEXT") private String specifications;
    @Column(nullable=false,length=100) private String quantity;
    @Column(columnDefinition="TEXT") private String application_scene;

    @Column(columnDefinition="ENUM('immediate','within_week','within_month','flexible')", nullable=false)
    private String urgency = "flexible";
    @Column(columnDefinition="TEXT") private String additional_requirements;
    private String budget_range;
    @Column(columnDefinition="ENUM('email','phone','meeting')", nullable=false)
    private String preferred_contact_method = "email";

    @Column(columnDefinition="ENUM('new','quoted','follow_up','won','lost')", nullable=false)
    private String status = "new";

    private BigDecimal quoted_amount;
    private Timestamp quoted_at;
    private Integer assigned_to;
    @Column(columnDefinition="TEXT") private String internal_notes;

    // tracking fields (for attribution and analysis)
    private String utm_source; private String utm_medium; private String utm_campaign; private String utm_term; private String utm_content;
    private String gclid; private String fbclid;
    @Column(length=512) private String landing_page; @Column(length=512) private String referrer;
    private String ga_client_id; private String ga_session_id;

    private Timestamp created_at; private Timestamp updated_at;
}
