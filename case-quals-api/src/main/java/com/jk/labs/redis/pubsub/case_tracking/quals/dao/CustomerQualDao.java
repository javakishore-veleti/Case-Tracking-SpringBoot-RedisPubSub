package com.jk.labs.redis.pubsub.case_tracking.quals.dao;

import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualCtx;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualItem;
import com.jk.labs.redis.pubsub.case_tracking.quals.dto.CustomerQualResp;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class CustomerQualDao {

    private static final String FIND_ALL = """
            SELECT qual_id, account_number, channel, vin, qual_code, qual_name,
                   qual_status, program_code, effective_on, expires_on
            FROM customer_qual
            ORDER BY qual_id
            """;

    private static final RowMapper<CustomerQualItem> ROW_MAPPER = (rs, rowNum) -> new CustomerQualItem(
            rs.getString("qual_id"),
            rs.getString("account_number"),
            rs.getString("channel"),
            rs.getString("vin"),
            rs.getString("qual_code"),
            rs.getString("qual_name"),
            rs.getString("qual_status"),
            rs.getString("program_code"),
            rs.getDate("effective_on").toLocalDate(),
            rs.getDate("expires_on").toLocalDate());

    private final JdbcTemplate jdbcTemplate;

    public CustomerQualDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * The fake qualification set is the whole seeded table. Every call returns those 100 rows.
     * The context still travels with the call so the cache key can vary by channel and account.
     */
    public CustomerQualResp findCustomerQuals(CustomerQualCtx ctx) {
        Objects.requireNonNull(ctx, "ctx");
        List<CustomerQualItem> qualifications = jdbcTemplate.query(FIND_ALL, ROW_MAPPER);
        return new CustomerQualResp(qualifications);
    }
}
