package com.newapi.yzjs.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 将数据库中的 bigint 秒级时间戳与 Java Date 互相转换。
 * 仅用于明确标注的字段，避免影响 datetime 列。
 */
@MappedJdbcTypes(JdbcType.BIGINT)
@MappedTypes(Date.class)
public class BigintToDateTypeHandler extends BaseTypeHandler<Date> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Date parameter, JdbcType jdbcType) throws SQLException {
        ps.setLong(i, parameter.getTime() / 1000);
    }

    @Override
    public Date getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toDate(rs.getLong(columnName), rs.wasNull());
    }

    @Override
    public Date getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toDate(rs.getLong(columnIndex), rs.wasNull());
    }

    @Override
    public Date getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toDate(cs.getLong(columnIndex), cs.wasNull());
    }

    private Date toDate(long seconds, boolean isNull) {
        if (isNull || seconds <= 0) {
            return null;
        }
        return new Date(seconds * 1000);
    }
}
