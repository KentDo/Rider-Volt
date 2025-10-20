package team.five.evstationbasedrentalsystem.config;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;

import java.io.Serializable;
import java.sql.*;

public class PostgreSQLAccountStatusType implements UserType<AccountStatus> {

    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    @Override
    public Class<AccountStatus> returnedClass() {
        return AccountStatus.class;
    }

    @Override
    public boolean equals(AccountStatus x, AccountStatus y) {
        return x == y;
    }

    @Override
    public int hashCode(AccountStatus x) {
        return x != null ? x.hashCode() : 0;
    }

    @Override
    public AccountStatus nullSafeGet(ResultSet rs, int position, SharedSessionContractImplementor session, Object owner) throws SQLException {
        String columnValue = rs.getString(position);
        if (rs.wasNull()) {
            return null;
        }
        return AccountStatus.valueOf(columnValue);
    }

    @Override
    public void nullSafeSet(PreparedStatement st, AccountStatus value, int index, SharedSessionContractImplementor session) throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
        } else {
            st.setObject(index, value.name(), Types.OTHER);
        }
    }

    @Override
    public AccountStatus deepCopy(AccountStatus value) {
        return value;
    }

    @Override
    public boolean isMutable() {
        return false;
    }

    @Override
    public Serializable disassemble(AccountStatus value) {
        return value;
    }

    @Override
    public AccountStatus assemble(Serializable cached, Object owner) {
        return (AccountStatus) cached;
    }

    @Override
    public AccountStatus replace(AccountStatus original, AccountStatus target, Object owner) {
        return original;
    }
}
