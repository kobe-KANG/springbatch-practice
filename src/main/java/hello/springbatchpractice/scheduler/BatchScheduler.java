package hello.springbatchpractice.scheduler;


import hello.springbatchpractice.repository.TaskRunHistRepository;
import hello.springbatchpractice.repository.TestSrcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.stream.LongStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchScheduler {

    @Value("${env.vmname}")
    private String vmname;

    private Random random = new Random();

    private final JobLauncher jobLauncher;
    private final Job taskletJob;
    private final Job chunkJob;
    private final TaskRunHistRepository taskRunHistRepository;
    private final TestSrcRepository testSrcRepository;

    @Scheduled(cron = "0/5 * * * * ?")
    @SchedulerLock(name = "taskletJobLock", lockAtLeastFor = "2s", lockAtMostFor = "4s")
    public void taskletJobLauncher() throws Exception {
        jobLauncher.run(taskletJob, new JobParametersBuilder()
                .addLocalDateTime("time", LocalDateTime.now())
                .addString("Executor", vmname)
                .toJobParameters());
    }


    @Scheduled(cron = "0/5 * * * * ?")
    @SchedulerLock(name = "chunkJobLock", lockAtLeastFor = "2s", lockAtMostFor = "4s")
    public void chunkJobLauncher() throws Exception {
        jobLauncher.run(chunkJob, new JobParametersBuilder()
                .addLocalDateTime("time", LocalDateTime.now())
                .addString("Executor", vmname)
                .toJobParameters());
    }


    @Scheduled(cron = "0/3 * * * * ?")
    @SchedulerLock(name = "createTestData", lockAtLeastFor = "1s", lockAtMostFor = "2s")
    public void createTestDataScheduler() {
        taskRunHistRepository.addHist(vmname, "CRE_DATA_BATCH", "Create Test Data Job Execution");

        long num = random.nextInt(51);
        LongStream longs = random.longs(num, 1, 100);
        longs.forEach(value -> testSrcRepository.addItem(LocalDateTime.now(), value));

        //List<TestSrcDto> addedItems = testSrcRepository.findItemsBetweenDates(LocalDateTime.now().minusSeconds(1), LocalDateTime.now().plusSeconds(1));
        //log.info("Added Test Data - num : {}", addedItems.size());
    }

}
