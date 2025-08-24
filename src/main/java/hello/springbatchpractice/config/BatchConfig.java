package hello.springbatchpractice.config;


import hello.springbatchpractice.batch.ChunkJobListener;
import hello.springbatchpractice.batch.StartTasklet;
import hello.springbatchpractice.batch.TaskletJobListener;
import hello.springbatchpractice.dto.TestSrcDto;
import hello.springbatchpractice.dto.TestTgtDto;
import hello.springbatchpractice.mapper.TestSrcRowMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.configuration.support.DefaultBatchConfiguration;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.*;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.support.SqlPagingQueryProviderFactoryBean;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
public class BatchConfig extends DefaultBatchConfiguration {

    private final DataSource dataSource;
    private final TaskletJobListener taskletJobListener;
    private final ChunkJobListener chunkJobListener;

    @Bean
    public Job taskletJob(JobRepository jobRepository, Step taskletStartStep, Step taskletEndStep) {
        return new JobBuilder("taskletJob", jobRepository)
                .listener(taskletJobListener)
                .incrementer(new RunIdIncrementer())
                .start(taskletStartStep)
                .on("ERROR")
                .stop()
                .on("COMPLETED")
                .to(taskletEndStep)
                .end()
                .build();
    }

    // StartTasklet : 커스텀 클래스 정의 (tasklet 인터페이스 상속)
    @Bean
    @JobScope
    Step taskletStartStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("taskletStartStep", jobRepository)
                .tasklet(new StartTasklet(), transactionManager)
                .build();
    }

    // EndTasklet : 익명 클래스 사용 (Anonymous class)
    @Bean
    @JobScope
    Step taskletEndStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("taskletEndStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("EndTasklet");
                    contribution.setExitStatus(new ExitStatus("COMPLETED"));
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }


    @Bean
    public Job chunkJob(JobRepository jobRepository, Step chunkStep) {
        return new JobBuilder("chunkJob", jobRepository)
                .listener(chunkJobListener)
                .start(chunkStep)
                .build();
    }

    // Test Source 테이블 내 데이터를 읽어서 Test Target 테이블에 넣어 줌
    // Test Target에는 Source로 받은거의
    @Bean
    @JobScope
    Step chunkStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {

        final ItemProcessor<TestSrcDto, TestTgtDto> itemProcessor = item -> {
            // log.info("processing item : {}", item);
            return TestTgtDto.builder()
                    .regTmstp(LocalDateTime.now())
                    .beforeValue(item.getSrcValue())
                    .afterValue(item.getSrcValue() * 100)
                    .build();
        };

        return new StepBuilder("chunkStep", jobRepository)
                // <ItemReader에서 읽는 입력 타입, ItemWriter에 넘겨줄 출력 타입>chunk(묶음 처리 수량, 트랜)
                .<TestSrcDto, TestTgtDto>chunk(10, transactionManager)
                .reader(chunkJobReader())
                .processor(itemProcessor)
                .writer(chunkJobWriter())
                .build();
    }

    @Bean
    @StepScope
    public JdbcPagingItemReader<TestSrcDto> chunkJobReader() {
        SqlPagingQueryProviderFactoryBean provider = new SqlPagingQueryProviderFactoryBean();
        provider.setDataSource(dataSource);
        provider.setDatabaseType("H2");
        provider.setSelectClause("SELECT REG_TMSTP, SRC_VALUE");
        provider.setFromClause("FROM TEST_SRC");
        provider.setWhereClause("WHERE REG_TMSTP BETWEEN DATEADD('SECOND', -10, CURRENT_TIMESTAMP) AND DATEADD('SECOND', -5, CURRENT_TIMESTAMP)");
        provider.setSortKey("REG_TMSTP");

        return new JdbcPagingItemReaderBuilder<TestSrcDto>()
                .name("srcReader")
                .dataSource(dataSource)
                .queryProvider(getSrcQueryProvider())
                .rowMapper(new TestSrcRowMapper())
                .pageSize(10)
                .build();
    }

    private PagingQueryProvider getSrcQueryProvider() {
        SqlPagingQueryProviderFactoryBean provider = new SqlPagingQueryProviderFactoryBean();
        provider.setDataSource(dataSource);
        provider.setSelectClause("SELECT REG_TMSTP, SRC_VALUE");
        provider.setFromClause("FROM TEST_SRC");
        provider.setWhereClause("WHERE REG_TMSTP BETWEEN DATEADD('SECOND', -10, CURRENT_TIMESTAMP) AND DATEADD('SECOND', -5, CURRENT_TIMESTAMP)");

        Map<String, Order> sortKeys = new HashMap<>(1);
        sortKeys.put("REG_TMSTP", Order.ASCENDING);
        provider.setSortKeys(sortKeys);

        try {
            return provider.getObject();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    @StepScope
    public JdbcBatchItemWriter<TestTgtDto> chunkJobWriter() {
        JdbcBatchItemWriter<TestTgtDto> writer = new JdbcBatchItemWriter<>();
        String sql = "INSERT INTO TEST_TGT (REG_TMSTP, BEFORE_VALUE, AFTER_VALUE) " +
                "VALUES (:regTmstp, :beforeValue, :afterValue)";
        writer.setSql(sql);
        writer.setDataSource(dataSource);
        writer.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>());
        return writer;
    }

}
