package hello.springbatchpractice.mapper;

import hello.springbatchpractice.dto.TestSrcDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TestSrcRowMapper implements RowMapper<TestSrcDto> {

    public TestSrcDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return TestSrcDto.builder()
                .regTmstp(rs.getTimestamp("REG_TMSTP").toLocalDateTime())
                .srcValue(rs.getLong("SRC_VALUE"))
                .build();
    }
}
