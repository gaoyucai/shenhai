package com.example.admin.modules.product.entity;

import lombok.Data;

@Data
public class ProductI18nDocument {
    private String title;
    private String url;
    private String filename;
    private Long size;
    private String mimeType;
}
