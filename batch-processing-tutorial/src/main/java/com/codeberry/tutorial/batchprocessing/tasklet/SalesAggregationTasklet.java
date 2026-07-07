package com.codeberry.tutorial.batchprocessing.tasklet;

import com.codeberry.tutorial.batchprocessing.tasklet.base.BaseTasklet;
import com.codeberry.tutorial.batchprocessing.service.SalesAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SalesAggregationTasklet extends BaseTasklet {

    private final SalesAggregationService salesAggregationService;

    @Override
    protected void doExecute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        salesAggregationService.aggregateSales();
    }
}
