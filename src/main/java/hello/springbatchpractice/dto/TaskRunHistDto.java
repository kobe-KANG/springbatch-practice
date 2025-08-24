package hello.springbatchpractice.dto;

import lombok.*;

import java.time.LocalDateTime;

@ToString
@Getter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class TaskRunHistDto {
    private LocalDateTime runTmstp;
    private String name;
    private String type;
    private String description;
}
