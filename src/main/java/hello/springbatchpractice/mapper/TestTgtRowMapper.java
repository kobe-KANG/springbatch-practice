package hello.springbatchpractice.mapper;

import hello.springbatchpractice.dto.TestTgtDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TestTgtRowMapper implements RowMapper<TestTgtDto> {
    public TestTgtDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return TestTgtDto.builder()
                .regTmstp(rs.getTimestamp("reg_tmstp").toLocalDateTime())
                .beforeValue(rs.getLong("before_value"))
                .afterValue(rs.getLong("after_value"))
                .build();
    }
}
