package team.five.evstationbasedrentalsystem.config;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

import java.io.Serializable;
import java.sql.*;

public class PostgreSQLBillingStatusType implements UserType<BillingStatus> {

    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    @Override
    public Class<BillingStatus> returnedClass() {
        return BillingStatus.class;
    }

    @Override
    public boolean equals(BillingStatus x, BillingStatus y) {
        return x == y;
    }

    @Override
    public int hashCode(BillingStatus x) {
        return x != null ? x.hashCode() : 0;
    }

    @Override
    public BillingStatus nullSafeGet(ResultSet rs, int position, SharedSessionContractImplementor session, Object owner) throws SQLException {
        String columnValue = rs.getString(position);
        if (rs.wasNull()) {
            return null;
        }
        return BillingStatus.valueOf(columnValue);
    }

    @Override
    public void nullSafeSet(PreparedStatement st, BillingStatus value, int index, SharedSessionContractImplementor session) throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
        } else {
            st.setObject(index, value.name(), Types.OTHER);
        }
    }

    @Override
    public BillingStatus deepCopy(BillingStatus value) {
        return value;
    }

    @Override
    public boolean isMutable() {
        return false;
    }

    @Override
    public Serializable disassemble(BillingStatus value) {
        return value;
    }

    @Override
    public BillingStatus assemble(Serializable cached, Object owner) {
        return (BillingStatus) cached;
    }
}
