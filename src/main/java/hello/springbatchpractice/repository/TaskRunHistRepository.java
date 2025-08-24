package hello.springbatchpractice.repository;

import hello.springbatchpractice.dto.TaskRunHistDto;
import hello.springbatchpractice.mapper.TaskRunHistRowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class TaskRunHistRepository {

    private final NamedParameterJdbcTemplate template;

    public int addHist(String name, String type, String description) {
        String sql = "insert into TASK_RUN_HIST (run_tmstp, name, type, description) values (:run_tmstp, :name, :type, :description)";

        SqlParameterSource param = new MapSqlParameterSource()
                .addValue("run_tmstp", LocalDateTime.now())
                .addValue("name", name)
                .addValue("type", type)
                .addValue("description", description);

        return template.update(sql, param);
    }

    public TaskRunHistDto getLatestHist(String name, String type) {
        String sql = "SELECT RUN_TMSTP, NAME, TYPE, DESCRIPTION FROM TASK_RUN_HIST " +
                "WHERE NAME = :name AND TYPE = :type " +
                "ORDER BY RUN_TMSTP DESC LIMIT 1";

        Map<String, Object> param = Map.of("name", name, "type", type);
        List<TaskRunHistDto> res = template.query(sql, param, new TaskRunHistRowMapper());

        if(res.isEmpty())   return null;
        else                return res.get(0);
    }

}
