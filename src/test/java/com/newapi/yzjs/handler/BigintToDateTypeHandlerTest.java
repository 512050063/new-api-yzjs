package com.newapi.yzjs.handler;

import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BigintToDateTypeHandlerTest {

    private final BigintToDateTypeHandler handler = new BigintToDateTypeHandler();

    @Test
    void shouldConvertSecondsToDate() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("created_time")).thenReturn(1779239894L);
        when(rs.wasNull()).thenReturn(false);

        Date result = handler.getNullableResult(rs, "created_time");

        assertNotNull(result);
        assertEquals(1779239894L * 1000, result.getTime());
    }

    @Test
    void shouldReturnNullForZeroOrNullTimestamp() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("test_time")).thenReturn(0L);
        when(rs.wasNull()).thenReturn(false);

        assertNull(handler.getNullableResult(rs, "test_time"));

        when(rs.getLong("test_time")).thenReturn(0L);
        when(rs.wasNull()).thenReturn(true);
        assertNull(handler.getNullableResult(rs, "test_time"));
    }

    @Test
    void shouldWriteDateAsSeconds() throws Exception {
        PreparedStatement ps = mock(PreparedStatement.class);
        Date date = new Date(1779239894000L);

        handler.setNonNullParameter(ps, 1, date, null);

        verify(ps).setLong(1, 1779239894L);
    }
}
