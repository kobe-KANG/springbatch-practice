package hello.springbatchpractice.dto;

import lombok.*;

import java.time.LocalDateTime;

@ToString
@Builder
@Getter
@AllArgsConstructor
@RequiredArgsConstructor
public class TestTgtDto {
    private LocalDateTime regTmstp;
    private Long beforeValue;
    private Long afterValue;
}
