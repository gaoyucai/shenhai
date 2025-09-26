// modules/form/controller/PublicFormController.java
package com.example.admin.modules.form.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.form.entity.*;
import com.example.admin.modules.form.repo.*;
import com.example.admin.modules.mail.service.MailNotificationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.*;
import javax.validation.Valid;
import org.springframework.util.StringUtils;

@RestController @Validated
@RequestMapping("/api")
public class PublicFormController {
    private final ContactSubmissionRepository contactRepo;
    private final QuoteRequestRepository quoteRepo;
    private final MailNotificationService mailNotificationService;
    public PublicFormController(ContactSubmissionRepository c, QuoteRequestRepository q, MailNotificationService mailNotificationService){ this.contactRepo=c; this.quoteRepo=q; this.mailNotificationService = mailNotificationService; }

    // Spec: POST /api/contact/message
    @PostMapping("/contact/message")
    public ApiResponse<?> submitContact(@Valid @RequestBody ContactDTO dto, HttpServletRequest req){
        ContactSubmission cs = new ContactSubmission();
        cs.setName(dto.name); cs.setEmail(dto.email); cs.setCompany(dto.company);
        cs.setPhone(dto.phone); cs.setSubject(dto.subject); cs.setMessage(dto.message);
        cs.setSource("contact_form"); cs.setIp_address(req.getRemoteAddr());
        cs.setLang(StringUtils.hasText(dto.lang) ? dto.lang.trim() : null);
        String region = resolveRegion(dto);
        cs.setRegion(region);
        cs.setUser_agent(req.getHeader("User-Agent"));
        // tracking
        cs.setUtm_source(dto.utm_source); cs.setUtm_medium(dto.utm_medium); cs.setUtm_campaign(dto.utm_campaign);
        cs.setUtm_term(dto.utm_term); cs.setUtm_content(dto.utm_content);
        cs.setGclid(dto.gclid); cs.setFbclid(dto.fbclid);
        cs.setLanding_page(dto.landing_page!=null? dto.landing_page : req.getRequestURL().toString());
        cs.setReferrer(dto.referrer!=null? dto.referrer : req.getHeader("Referer"));
        cs.setGa_client_id(dto.ga_client_id); cs.setGa_session_id(dto.ga_session_id);
        contactRepo.save(cs);
        mailNotificationService.sendContactSubmission(cs);
        java.util.Map<String,Object> data = new java.util.LinkedHashMap<>();
        data.put("messageId", String.valueOf(cs.getId()));
        return ApiResponse.ok(data, "Contact message submitted");
    }
    public static class ContactDTO{
        @NotBlank public String name;
        @Email @NotBlank public String email;
        public String company; public String phone; public String subject;
        @NotBlank public String message;
        public String lang; public String region;
        public String utm_source; public String utm_medium; public String utm_campaign; public String utm_term; public String utm_content;
        public String gclid; public String fbclid; public String landing_page; public String referrer;
        public String ga_client_id; public String ga_session_id;
    }

    private String resolveRegion(ContactDTO dto) {
        if (StringUtils.hasText(dto.region)) {
            return dto.region.trim();
        }
        if (StringUtils.hasText(dto.lang)) {
            switch (dto.lang.trim().toLowerCase()) {
                case "zh":
                case "zh-cn":
                    return "china";
                case "ja":
                case "ja-jp":
                    return "japan";
                case "de":
                case "de-de":
                    return "germany";
                default:
                    return dto.lang.trim().toLowerCase();
            }
        }
        return "default";
    }

    // Spec: POST /api/quote/request
    @PostMapping("/quote/request")
    public ApiResponse<?> submitQuote(@Valid @RequestBody QuoteDTO dto, HttpServletRequest req){
        QuoteRequest q = new QuoteRequest();
        q.setCompany_name(dto.company);
        q.setContact_person(dto.name);
        q.setEmail(dto.email);
        q.setPhone(dto.phone);
        // optional: country not in spec
        // q.setCountry(dto.country);
        q.setProduct_category(dto.product_id);
        q.setSpecifications(dto.requirements);
        q.setQuantity(dto.quantity == null ? null : String.valueOf(dto.quantity));
        // optional fields not present in spec are left as defaults
        // tracking
        q.setUtm_source(dto.utm_source); q.setUtm_medium(dto.utm_medium); q.setUtm_campaign(dto.utm_campaign);
        q.setUtm_term(dto.utm_term); q.setUtm_content(dto.utm_content);
        q.setGclid(dto.gclid); q.setFbclid(dto.fbclid);
        q.setLanding_page(dto.landing_page!=null? dto.landing_page : req.getHeader("Referer"));
        q.setReferrer(dto.referrer!=null? dto.referrer : req.getHeader("Referer"));
        q.setGa_client_id(dto.ga_client_id); q.setGa_session_id(dto.ga_session_id);
        quoteRepo.save(q);
        java.util.Map<String,Object> data = new java.util.LinkedHashMap<>();
        data.put("quoteId", String.valueOf(q.getId()));
        return ApiResponse.ok(data, "Quote request submitted");
    }
    public static class QuoteDTO{
        // Align to OpenAPI (QuoteRequest)
        @NotBlank public String name;
        @Email @NotBlank public String email;
        public String company; public String phone;
        @NotBlank public String product_id;
        @NotNull public Integer quantity;
        public String requirements; public String timeline;
        // tracking optional
        public String utm_source; public String utm_medium; public String utm_campaign; public String utm_term; public String utm_content;
        public String gclid; public String fbclid; public String landing_page; public String referrer;
        public String ga_client_id; public String ga_session_id;
    }
}
