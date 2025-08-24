package hello.springbatchpractice.batch;

import hello.springbatchpractice.dto.TaskRunHistDto;
import hello.springbatchpractice.dto.TestTgtDto;
import hello.springbatchpractice.repository.TaskRunHistRepository;
import hello.springbatchpractice.repository.TestTgtRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChunkJobListener implements JobExecutionListener {

    @Value("${env.vmname}")
    private String vmname;

    private final TaskRunHistRepository taskRunHistRepository;
    private final TestTgtRepository testTgtRepository;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("=========== beforeJob (chunk) ===========");

        TaskRunHistDto latestHist = taskRunHistRepository.getLatestHist(vmname, "CHUNK_BATCH");
        if(latestHist != null)
            log.info("▶ Chunk Latest hist: {}", latestHist);

        List<TestTgtDto> processedItems = testTgtRepository.findItemsBetweenDates(LocalDateTime.now().minusSeconds(10), LocalDateTime.now());
        log.info("▶ Processed Item Counts within late 10 seconds : {}", processedItems.size());

        taskRunHistRepository.addHist(vmname, "CHUNK_BATCH", "ChunkJob Execution");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("=========== afterJob (chunk) ===========");
    }

}
