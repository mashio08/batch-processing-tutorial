package com.codeberry.tutorial.batchprocessing.config;

import com.codeberry.tutorial.batchprocessing.tasklet.SalesAggregationTasklet;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
@EnableBatchProcessing(dataSourceRef = "batchDataSource")
public class BatchConfig {

    // SpringBatchの邪魔なMeta情報を勝手に作成さないためにh2で管理させる
    @Bean(name = "batchDataSource")
    public DataSource batchDataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("batchMetaDb")
                .addScript("classpath:org/springframework/batch/core/schema-h2.sql")
                .build();
    }

    // 邪魔なMeta情報を勝手に作成さないためにh2で管理させた影響でDataSourceを直接上書きさせないと通常の処理でDB接続できない
    @Bean
    @Primary
    public DataSource dataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password,
            @Value("${spring.datasource.driver-class-name}") String driverClassName) {

        return DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(password)
                .driverClassName(driverClassName)
                .build();
    }

    @Bean
    @Primary
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public Job salesAggregationJob(JobRepository jobRepository, Step salesAggregationStep) {
        return new JobBuilder("salesAggregationJob", jobRepository)
                .start(salesAggregationStep)
                .build();
    }

    @Bean
    public Step salesAggregationStep(JobRepository jobRepository,
                                     SalesAggregationTasklet tasklet,
                                     PlatformTransactionManager transactionManager) {
        return new StepBuilder("salesAggregationStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }

    @Bean
    public ApplicationRunner targetJobRunner(JobLauncher jobLauncher, Job salesAggregationJob) {
        return args -> {
            jobLauncher.run(salesAggregationJob, new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters());
        };
    }
}
