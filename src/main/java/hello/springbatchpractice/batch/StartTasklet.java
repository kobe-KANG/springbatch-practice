package hello.springbatchpractice.batch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

@Slf4j
public class StartTasklet implements Tasklet {

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("StartTasklet");
        contribution.setExitStatus(new ExitStatus("COMPLETED")); // JobFlow 분기에서 on으로 비교할 때 사용
        return RepeatStatus.FINISHED; // tasklet이 반복 수행해야 하는지 여부를 결정
    }

}
