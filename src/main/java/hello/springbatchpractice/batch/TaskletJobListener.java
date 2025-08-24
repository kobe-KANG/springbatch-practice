package hello.springbatchpractice.batch;

import hello.springbatchpractice.dto.TaskRunHistDto;
import hello.springbatchpractice.repository.TaskRunHistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskletJobListener implements JobExecutionListener {

    @Value("${env.vmname}")
    private String vmname;

    private final TaskRunHistRepository taskRunHistRepository;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("=========== beforeJob (tasklet) ===========");
        TaskRunHistDto latestHist = taskRunHistRepository.getLatestHist(vmname, "TASKLET_BATCH");
        if(latestHist != null)
            log.info("▶ Tasklet Latest hist: {}", latestHist);

        taskRunHistRepository.addHist(vmname, "TASKLET_BATCH", "TaskletJob Execution");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("=========== afterJob (tasklet) ===========");
    }
}
