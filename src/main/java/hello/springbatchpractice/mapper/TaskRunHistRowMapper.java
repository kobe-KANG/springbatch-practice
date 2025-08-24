package hello.springbatchpractice.mapper;

import hello.springbatchpractice.dto.TaskRunHistDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TaskRunHistRowMapper implements RowMapper<TaskRunHistDto> {
    public TaskRunHistDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        return TaskRunHistDto.builder()
                .runTmstp(rs.getTimestamp("run_tmstp").toLocalDateTime())
                .name(rs.getString("name"))
                .type(rs.getString("type"))
                .description(rs.getString("description"))
                .build();
    }
}
