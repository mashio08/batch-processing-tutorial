package com.codeberry.tutorial.batchprocessing.mapper;

import com.codeberry.tutorial.batchprocessing.entity.BatchResult;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BatchResultMapper {
    @Insert("""
            INSERT INTO batch_result (
                batch_code,
                result, 
                operated_at
            ) VALUES (
                #{batchCode}, 
                #{result}, 
                #{operatedAt}
            )
            """)
    void insert(BatchResult batchResult);
}
