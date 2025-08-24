package hello.springbatchpractice.dto;

import lombok.*;

import java.time.LocalDateTime;

@ToString
@Getter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class TestSrcDto {
    private LocalDateTime regTmstp;
    private Long srcValue;
}
