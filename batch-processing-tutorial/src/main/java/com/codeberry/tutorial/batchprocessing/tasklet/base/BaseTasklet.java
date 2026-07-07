package com.codeberry.tutorial.batchprocessing.tasklet.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

/**
 * すべてのTaskletの基底となる抽象クラス.
 * 共通的なログ出力、エラーハンドリング、トランザクションのテンプレートを提供.
 */
public abstract class BaseTasklet implements Tasklet {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        String taskName = this.getClass().getSimpleName();
        logger.info(">>> [{}] start.", taskName);

        try {
            doExecute(contribution, chunkContext);
        } catch (Exception e) {
            logger.error("!!! [{}] error.", taskName, e);
            throw e;
        } finally {
            logger.info("<<< [{}] end.", taskName);
        }
        return RepeatStatus.FINISHED;
    }

    /**
     * 子クラスで実装する固有の業務ロジック.
     * BaseTasklet.execute から呼び出される.
     */
    protected abstract void doExecute(StepContribution contribution, ChunkContext chunkContext) throws Exception;
}
