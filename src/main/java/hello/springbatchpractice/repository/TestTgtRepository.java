package hello.springbatchpractice.repository;

import hello.springbatchpractice.dto.TestTgtDto;
import hello.springbatchpractice.mapper.TestTgtRowMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class TestTgtRepository {

    private final NamedParameterJdbcTemplate template;

    public int addItem(LocalDateTime regTmstp, Long beforeValue, Long afterValue) {
        String sql = "insert into TEST_TGT (reg_tmstp, before_value, after_value) values (:reg_tmstp, :before_value, :after_value)";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("reg_tmstp", regTmstp)
                .addValue("before_value", beforeValue)
                .addValue("after_value", afterValue);

        return template.update(sql, params);
    }

    public List<TestTgtDto> findItemsBetweenDates(LocalDateTime from, LocalDateTime to) {
        String sql = "SELECT REG_TMSTP, BEFORE_VALUE, AFTER_VALUE FROM TEST_TGT WHERE REG_TMSTP >= :from AND REG_TMSTP <  :to";

        Map<String, Object> params = Map.of("from", from, "to", to);
        return template.query(sql, params, new TestTgtRowMapper());
    }

}
