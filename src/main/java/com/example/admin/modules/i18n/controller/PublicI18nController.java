// modules/i18n/controller/PublicI18nController.java
package com.example.admin.modules.i18n.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.i18n.repo.StaticTranslationRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/translations")
public class PublicI18nController {
    private final StaticTranslationRepository staticRepo;
    public PublicI18nController(StaticTranslationRepository s){ this.staticRepo=s; }

    @GetMapping("/{lang}")
    public Map<String,Object> all(@PathVariable("lang") String lang,
                                  @RequestParam(value = "platform", required = false) String platform){
        Map<String,Object> result = new LinkedHashMap<>();
        List<com.example.admin.modules.i18n.entity.StaticTranslation> list = staticRepo.findActiveByLangAndPlatform(lang, platform);
        if ((list == null || list.isEmpty()) && platform != null && !platform.isEmpty()){
            list = staticRepo.findActiveByLangAndPlatform(lang, null);
        }
        list.forEach(st -> result.put(st.getTranslationKey(), st.getTranslationValue()));
        return result; // 返回裸 JSON 以符合 /translations/{lang}
    }

    @GetMapping("/{lang}/{context}")
    public ApiResponse<Map<String,String>> byContext(@PathVariable String lang,
                                                     @PathVariable String context,
                                                     @RequestParam(value = "platform", required = false) String platform){
        Map<String,String> map = new LinkedHashMap<>();
        List<com.example.admin.modules.i18n.entity.StaticTranslation> list = staticRepo.findActiveByLangContextPlatform(lang, context, platform);
        if ((list == null || list.isEmpty()) && platform != null && !platform.isEmpty()){
            list = staticRepo.findActiveByLangContextPlatform(lang, context, null);
        }
        list.forEach(st -> map.put(st.getTranslationKey(), st.getTranslationValue()));
        return ApiResponse.ok(map);
    }
}
