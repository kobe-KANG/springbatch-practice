package hello.springbatchpractice.repository;


import hello.springbatchpractice.dto.TestSrcDto;
import hello.springbatchpractice.mapper.TestSrcRowMapper;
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
public class TestSrcRepository {

    private final NamedParameterJdbcTemplate template;

    public int addItem(LocalDateTime regTmstp, Long srcValue) {
        String sql = "insert into TEST_SRC (reg_tmstp, src_value) values (:reg_tmstp, :src_value)";

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("reg_tmstp", regTmstp)
                .addValue("src_value", srcValue);

        return template.update(sql, params);
    }

    public List<TestSrcDto> findItemsBetweenDates(LocalDateTime from, LocalDateTime to) {
        String sql = "SELECT REG_TMSTP, SRC_VALUE FROM TEST_SRC WHERE REG_TMSTP >= :from AND REG_TMSTP <  :to";

        Map<String, Object> params = Map.of("from", from, "to", to);
        return template.query(sql, params, new TestSrcRowMapper());
    }
}
