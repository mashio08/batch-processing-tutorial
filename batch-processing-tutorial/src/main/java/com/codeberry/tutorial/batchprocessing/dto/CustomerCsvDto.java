package com.codeberry.tutorial.batchprocessing.dto;

import com.codeberry.tutorial.batchprocessing.entity.Customer;
import com.codeberry.tutorial.batchprocessing.entity.Employee;
import lombok.Data;
import java.util.List;

@Data
public class CustomerCsvDto {
    private Long employeeId;
    private String employeeName; // 名前もあった方がCSVらしいですね
    private Long totalSales;     // 合計金額

    public enum Header {
        EMPLOYEE_ID("従業員ID"),
        EMPLOYEE_NAME("従業員名"),
        TOTAL_SALES("売上合計");

        private final String label;
        Header(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    /**
     * 社員と複数の契約リストから、集計済みDTOを生成する.
     */
    public static CustomerCsvDto from(Employee employee, List<Customer> customers) {
        CustomerCsvDto dto = new CustomerCsvDto();
        dto.setEmployeeId(employee.getId());
        dto.setEmployeeName(employee.getName());

        long sum = customers.stream()
                .mapToLong(Customer::getAmount)
                .sum();

        dto.setTotalSales(sum);
        return dto;
    }
}
