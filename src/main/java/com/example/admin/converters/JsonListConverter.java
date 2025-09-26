// converters/JsonListConverter.java
package com.example.admin.converters;

import com.example.admin.common.util.JacksonUtils;
import javax.persistence.AttributeConverter;
import java.util.*;

public class JsonListConverter implements AttributeConverter<List<String>, String> {
    @Override public String convertToDatabaseColumn(List<String> attribute){
        if (attribute == null) return "[]";
        return JacksonUtils.toJson(attribute);
    }
    @Override public List<String> convertToEntityAttribute(String dbData){
        if (dbData==null || dbData.trim().isEmpty()) return new ArrayList<>();
        if ("null".equalsIgnoreCase(dbData.trim())) return new ArrayList<>();
        return JacksonUtils.toList(dbData, String.class);
    }
}