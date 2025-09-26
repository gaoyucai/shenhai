// common/util/JacksonUtils.java
package com.example.admin.common.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public class JacksonUtils {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    public static String toJson(Object o){ try { return MAPPER.writeValueAsString(o);} catch(Exception e){ throw new RuntimeException(e);} }
    public static <T> List<T> toList(String json, Class<T> clz){
        try { return MAPPER.readValue(json, MAPPER.getTypeFactory().constructCollectionType(List.class, clz)); }
        catch(Exception e){ throw new RuntimeException(e); }
    }
    public static <K,V> Map<K,V> toMap(String json, Class<K> k, Class<V> v){
        try { return MAPPER.readValue(json, MAPPER.getTypeFactory().constructMapType(Map.class, k, v)); }
        catch(Exception e){ throw new RuntimeException(e); }
    }
    public static Map<String,Object> toAnyMap(String json){
        try { return MAPPER.readValue(json, new TypeReference<Map<String,Object>>(){}); }
        catch(Exception e){ throw new RuntimeException(e); }
    }
}