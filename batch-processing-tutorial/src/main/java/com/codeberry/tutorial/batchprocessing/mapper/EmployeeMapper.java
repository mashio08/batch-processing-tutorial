package com.codeberry.tutorial.batchprocessing.mapper;

import com.codeberry.tutorial.batchprocessing.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface EmployeeMapper {
    @Select("SELECT * FROM employee")
    List<Employee> findAll();
}
