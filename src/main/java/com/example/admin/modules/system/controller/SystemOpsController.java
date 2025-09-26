package com.example.admin.modules.system.controller;

import com.example.admin.common.api.ApiResponse;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/system")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class SystemOpsController {
    private final CacheManager cacheManager;
    public SystemOpsController(CacheManager cacheManager){ this.cacheManager = cacheManager; }

    @PostMapping("/cache/clear")
    public ApiResponse<Map<String,Object>> clearCache(@RequestParam(required = false) List<String> caches){
        Map<String,Object> res = new LinkedHashMap<>();
        Collection<String> names = cacheManager.getCacheNames();
        int cleared = 0;
        for (String name : names){
            if (caches==null || caches.isEmpty() || caches.contains(name)){
                Cache c = cacheManager.getCache(name);
                if (c!=null){ c.clear(); cleared++; }
            }
        }
        res.put("cleared", cleared);
        res.put("available", new ArrayList<>(names));
        return ApiResponse.ok(res);
    }

    
}

