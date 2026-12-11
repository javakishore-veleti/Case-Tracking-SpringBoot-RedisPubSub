package com.jk.labs.redis.pubsub.case_tracking.orders.dao;

import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CreateOrderCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.CustomerOrdersResp;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.GetOrdersForCustomerCtx;
import com.jk.labs.redis.pubsub.case_tracking.orders.dto.OrderResp;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class CustomerOrderDao {

    private static final String FIND_BY_ACCOUNT = """
            SELECT order_id, order_number, account_number, channel, vin, order_type, order_status, created_at
            FROM customer_order
            WHERE account_number = ?
            ORDER BY created_at DESC, order_number
            """;

    private static final String INSERT = """
            INSERT INTO customer_order (
                order_id, order_number, account_number, channel, vin, order_type, order_status, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final RowMapper<OrderResp> ROW_MAPPER = (rs, rowNum) -> new OrderResp(
            rs.getString("order_id"),
            rs.getString("order_number"),
            rs.getString("account_number"),
            rs.getString("channel"),
            rs.getString("vin"),
            rs.getString("order_type"),
            rs.getString("order_status"),
            rs.getTimestamp("created_at").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public CustomerOrderDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CustomerOrdersResp findOrdersForCustomer(GetOrdersForCustomerCtx ctx) {
        List<OrderResp> orders = jdbcTemplate.query(FIND_BY_ACCOUNT, ROW_MAPPER, ctx.req().accountNumber());
        return new CustomerOrdersResp(orders);
    }

    public OrderResp insertOrder(CreateOrderCtx ctx) {
        String orderId = UUID.randomUUID().toString();
        String orderNumber = "ORD-" + orderId.substring(0, 8).toUpperCase();
        Instant createdAt = Instant.now();
        jdbcTemplate.update(
                INSERT,
                orderId,
                orderNumber,
                ctx.req().accountNumber(),
                ctx.req().channel(),
                ctx.req().vin(),
                ctx.req().orderType(),
                "CREATED",
                Timestamp.from(createdAt));
        return new OrderResp(
                orderId,
                orderNumber,
                ctx.req().accountNumber(),
                ctx.req().channel(),
                ctx.req().vin(),
                ctx.req().orderType(),
                "CREATED",
                createdAt);
    }
}
