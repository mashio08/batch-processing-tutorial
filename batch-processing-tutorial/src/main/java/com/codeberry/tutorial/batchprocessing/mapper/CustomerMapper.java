package com.codeberry.tutorial.batchprocessing.mapper;

import com.codeberry.tutorial.batchprocessing.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CustomerMapper {
    @Select("SELECT * FROM customer WHERE employee_id = #{employeeId}")
    List<Customer> findByEmployeeId(Long employeeId);
}
