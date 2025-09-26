package com.example.admin.converters;

import com.example.admin.common.util.JacksonUtils;
import com.example.admin.modules.product.entity.ProductI18nDocument;

import javax.persistence.AttributeConverter;
import java.util.ArrayList;
import java.util.List;

public class ProductI18nDocumentListConverter implements AttributeConverter<List<ProductI18nDocument>, String> {
    @Override
    public String convertToDatabaseColumn(List<ProductI18nDocument> attribute) {
        if (attribute == null) {
            return "[]";
        }
        return JacksonUtils.toJson(attribute);
    }

    @Override
    public List<ProductI18nDocument> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty() || "null".equalsIgnoreCase(dbData.trim())) {
            return new ArrayList<>();
        }
        return JacksonUtils.toList(dbData, ProductI18nDocument.class);
    }
}
