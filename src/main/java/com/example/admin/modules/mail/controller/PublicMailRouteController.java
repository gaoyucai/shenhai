package com.example.admin.modules.mail.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.mail.entity.MailRoute;
import com.example.admin.modules.mail.repo.MailRouteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/mail/routes")
public class PublicMailRouteController {
    private final MailRouteRepository repo;
    public PublicMailRouteController(MailRouteRepository r){ this.repo=r; }

    @GetMapping("/resolve")
    public ApiResponse<Map<String,Object>> resolve(@RequestParam String region){
        String key = (region==null? "" : region.trim());
        List<MailRoute> routes = key.isEmpty()? Collections.emptyList() : repo.findAllByRegionIgnoreCaseAndIsActive(key, true, Sort.by("id").ascending());
        if (routes.isEmpty()) {
            routes = repo.findAllByRegionIgnoreCaseAndIsActive("default", true, Sort.by("id").ascending());
        }
        Set<String> to = new LinkedHashSet<>();
        Set<String> cc = new LinkedHashSet<>();
        Set<String> bcc = new LinkedHashSet<>();
        for (MailRoute r : routes){
            split(r.getToEmails()).forEach(to::add);
            split(r.getCcEmails()).forEach(cc::add);
            split(r.getBccEmails()).forEach(bcc::add);
        }
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("region", key);
        m.put("to", new ArrayList<>(to));
        m.put("cc", new ArrayList<>(cc));
        m.put("bcc", new ArrayList<>(bcc));
        return ApiResponse.ok(m);
    }

    private List<String> split(String s){
        if (s==null || s.trim().isEmpty()) return Collections.emptyList();
        String[] arr = s.split(",");
        List<String> list = new ArrayList<>();
        for (String a : arr){
            String v = a==null? "" : a.trim();
            if (!v.isEmpty()) list.add(v);
        }
        return list;
    }
}


