package com.example.admin.modules.product.entity;

import lombok.Data;

@Data
public class SolutionDocument {
    private String title;
    private String url;
    private String filename;
    private Long size;
    private String mimeType;
}

