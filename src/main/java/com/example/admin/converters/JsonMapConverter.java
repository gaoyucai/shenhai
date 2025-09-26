// converters/JsonMapConverter.java
package com.example.admin.converters;

import com.example.admin.common.util.JacksonUtils;
import javax.persistence.AttributeConverter;
import java.util.*;

public class JsonMapConverter implements AttributeConverter<Map<String,String>, String> {
    @Override public String convertToDatabaseColumn(Map<String,String> attribute){
        if (attribute == null) return "{}";
        return JacksonUtils.toJson(attribute);
    }
    @Override public Map<String,String> convertToEntityAttribute(String dbData){
        if (dbData==null || dbData.trim().isEmpty()) return new HashMap<>();
        if ("null".equalsIgnoreCase(dbData.trim())) return new HashMap<>();
        return JacksonUtils.toMap(dbData, String.class, String.class);
    }
}