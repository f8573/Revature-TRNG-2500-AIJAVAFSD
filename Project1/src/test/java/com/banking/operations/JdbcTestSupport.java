package com.banking.operations;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

final class JdbcTestSupport {
    private JdbcTestSupport() {
    }

    static Connection connection(StatementFactory statementFactory) throws SQLException {
        Connection connection = mock(Connection.class);
        when(connection.prepareStatement(anyString()))
                .thenAnswer(invocation -> statementFactory.prepare(invocation.getArgument(0)));
        when(connection.prepareStatement(anyString(), anyInt()))
                .thenAnswer(invocation -> statementFactory.prepare(invocation.getArgument(0)));
        return connection;
    }

    static PreparedStatement statement(ResultSet resultSet, int updateCount) throws SQLException {
        PreparedStatement statement = mock(PreparedStatement.class);
        if (resultSet != null) {
            when(statement.executeQuery()).thenReturn(resultSet);
        }
        when(statement.executeUpdate()).thenReturn(updateCount);
        return statement;
    }

    static StatementFactory sequence(PreparedStatement... statements) {
        Deque<PreparedStatement> queued = new ArrayDeque<>(Arrays.asList(statements));
        return sql -> {
            if (queued.isEmpty()) {
                throw new SQLException("Unexpected statement: " + sql);
            }
            return queued.removeFirst();
        };
    }

    @SafeVarargs
    static ResultSet rows(Map<String, Object>... values) throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        List<Map<String, Object>> rows = new ArrayList<>(Arrays.asList(values));
        AtomicInteger cursor = new AtomicInteger(-1);
        when(resultSet.next()).thenAnswer(invocation -> cursor.incrementAndGet() < rows.size());
        when(resultSet.getInt(anyString())).thenAnswer(invocation -> number(rows, cursor, invocation.getArgument(0)).intValue());
        when(resultSet.getLong(anyString())).thenAnswer(invocation -> number(rows, cursor, invocation.getArgument(0)).longValue());
        when(resultSet.getString(anyString())).thenAnswer(invocation -> (String) value(rows, cursor, invocation.getArgument(0)));
        when(resultSet.getBigDecimal(anyString()))
                .thenAnswer(invocation -> (BigDecimal) value(rows, cursor, invocation.getArgument(0)));
        when(resultSet.getDate(anyString())).thenAnswer(invocation -> (Date) value(rows, cursor, invocation.getArgument(0)));
        when(resultSet.getTimestamp(anyString()))
                .thenAnswer(invocation -> (Timestamp) value(rows, cursor, invocation.getArgument(0)));
        return resultSet;
    }

    static Map<String, Object> row(Object... entries) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int index = 0; index < entries.length; index += 2) {
            row.put((String) entries[index], entries[index + 1]);
        }
        return row;
    }

    private static Number number(List<Map<String, Object>> rows, AtomicInteger cursor, String column) {
        return (Number) value(rows, cursor, column);
    }

    private static Object value(List<Map<String, Object>> rows, AtomicInteger cursor, String column) {
        return rows.get(cursor.get()).get(column);
    }

    interface StatementFactory {
        PreparedStatement prepare(String sql) throws SQLException;
    }
}
