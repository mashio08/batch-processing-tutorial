package com.codeberry.tutorial.batchprocessing.entity.enums;

public enum BatchCode {
    SALES_AGG_001("売上集計バッチ");

    private final String description;
    BatchCode(String description) { this.description = description; }
}
