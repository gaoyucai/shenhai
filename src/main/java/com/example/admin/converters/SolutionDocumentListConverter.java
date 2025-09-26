package com.example.admin.converters;

import com.example.admin.common.util.JacksonUtils;
import com.example.admin.modules.product.entity.SolutionDocument;

import javax.persistence.AttributeConverter;
import java.util.ArrayList;
import java.util.List;

public class SolutionDocumentListConverter implements AttributeConverter<List<SolutionDocument>, String> {
    @Override
    public String convertToDatabaseColumn(List<SolutionDocument> attribute) {
        if (attribute == null) {
            return "[]";
        }
        return JacksonUtils.toJson(attribute);
    }

    @Override
    public List<SolutionDocument> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty() || "null".equalsIgnoreCase(dbData.trim())) {
            return new ArrayList<>();
        }
        return JacksonUtils.toList(dbData, SolutionDocument.class);
    }
}

