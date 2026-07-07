package com.codeberry.tutorial.batchprocessing.service.impl;

import com.codeberry.tutorial.batchprocessing.dto.CustomerCsvDto;
import com.codeberry.tutorial.batchprocessing.dto.enums.CustomerCsvHeader;
import com.codeberry.tutorial.batchprocessing.entity.BatchResult;
import com.codeberry.tutorial.batchprocessing.entity.Customer;
import com.codeberry.tutorial.batchprocessing.entity.Employee;
import com.codeberry.tutorial.batchprocessing.entity.enums.BatchCode;
import com.codeberry.tutorial.batchprocessing.entity.enums.BatchStatus;
import com.codeberry.tutorial.batchprocessing.mapper.BatchResultMapper;
import com.codeberry.tutorial.batchprocessing.mapper.CustomerMapper;
import com.codeberry.tutorial.batchprocessing.mapper.EmployeeMapper;
import com.codeberry.tutorial.batchprocessing.service.SalesAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * SalesAggregationServiceの実装クラス.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SalesAggregationServiceImpl implements SalesAggregationService {

    private final EmployeeMapper employeeMapper;
    private final CustomerMapper customerMapper;
    private final BatchResultMapper batchResultMapper;

    private static final String DIRECTORY_OUTPUT = "batch_files";
    private static final String OUTPUT_FILE_SEPARATOR = ",";
    private static final String OUTPUT_FILE_NAME = "customer.csv";

    @Override
    public void aggregateSales() {
        log.info("--- [Service] start aggregate processing. ---");

        // 1. 全社員を取得
        final List<Employee> employees = employeeMapper.findAll();

        // 2. 敢えて n + 1 を実装w
        final List<CustomerCsvDto> csvDataList = employees.stream()
                .map(this::convertToCustomerCsvDto)
                .toList();

        // 3. CSV出力
        BatchStatus status = BatchStatus.SUCCESS;
        try {
            writeCsv(csvDataList);
        } catch (IOException e) {
            log.error("CSV process failed. : {}", e.getMessage());
            status = BatchStatus.FAIL;
        }

        // 4. バッチ結果
        batchResultMapper.insert(BatchResult.create(BatchCode.SALES_AGG_001, status));

        log.info("--- [Service] completed aggregate processing. ---");
    }

    /**
     * CSVファイルへの書き出し.
     */
    private void writeCsv(List<CustomerCsvDto> data) throws IOException {
        final Path targetDir = prepareDirectory();
        Path csvFile = targetDir.resolve(OUTPUT_FILE_NAME);

        final String header = Stream.of(CustomerCsvHeader.values())
                .map(CustomerCsvHeader::getLabel)
                .collect(Collectors.joining(OUTPUT_FILE_SEPARATOR));

        final Stream<String> dataLines = data.stream()
                .map(dto -> String.join(OUTPUT_FILE_SEPARATOR,
                        String.valueOf(dto.getEmployeeId()),
                        dto.getEmployeeName(),
                        String.valueOf(dto.getTotalSales())));

        List<String> allLines = Stream.concat(Stream.of(header), dataLines).toList();
        Files.write(csvFile, allLines, StandardCharsets.UTF_8);
    }

    /**
     * 社員情報を元に、契約情報の取得と集計を行いDTOに変換する.
     */
    private CustomerCsvDto convertToCustomerCsvDto(Employee employee) {
        List<Customer> customers = customerMapper.findByEmployeeId(employee.getId());
        return CustomerCsvDto.from(employee, customers);
    }

    /**
     * 実行日の出力ディレクトリをクリーンアップして作成する.
     */
    private Path prepareDirectory() throws IOException {
        final String dateDirName = LocalDate.now().toString();
        final Path targetDir = Paths.get(DIRECTORY_OUTPUT, dateDirName);

        if (Files.exists(targetDir)) {
            try (Stream<Path> walk = Files.walk(targetDir)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try { Files.delete(path); }
                            catch (IOException e) { log.error("Delete failed: {}", path); }
                        });
            }
        }

        Files.createDirectories(targetDir);
        return targetDir;
    }
}
