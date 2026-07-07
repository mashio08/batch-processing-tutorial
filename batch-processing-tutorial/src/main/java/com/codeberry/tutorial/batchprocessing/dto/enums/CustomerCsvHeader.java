package com.codeberry.tutorial.batchprocessing.dto.enums;

import com.codeberry.tutorial.batchprocessing.dto.CustomerCsvDto;

import java.util.function.Function;

public enum CustomerCsvHeader {
    EMPLOYEE_ID("従業員ID", CustomerCsvDto::getEmployeeId),
    EMPLOYEE_NAME("従業員名", CustomerCsvDto::getEmployeeName),
    TOTAL_SALES("売上合計", CustomerCsvDto::getTotalSales);

    private final String label;
    private final Function<CustomerCsvDto, Object> extractor;

    CustomerCsvHeader(String label, Function<CustomerCsvDto, Object> extractor) {
        this.label = label;
        this.extractor = extractor;
    }

    public String getLabel() {
        return label;
    }
}
