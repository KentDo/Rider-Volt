package team.five.evstationbasedrentalsystem.config;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;
import team.five.evstationbasedrentalsystem.enums.AccountRole;

import java.io.Serializable;
import java.sql.*;

public class PostgreSQLAccountRoleType implements UserType<AccountRole> {

    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    @Override
    public Class<AccountRole> returnedClass() {
        return AccountRole.class;
    }

    @Override
    public boolean equals(AccountRole x, AccountRole y) {
        return x == y;
    }

    @Override
    public int hashCode(AccountRole x) {
        return x != null ? x.hashCode() : 0;
    }

    @Override
    public AccountRole nullSafeGet(ResultSet rs, int position, SharedSessionContractImplementor session, Object owner) throws SQLException {
        String columnValue = rs.getString(position);
        if (rs.wasNull()) {
            return null;
        }
        return AccountRole.valueOf(columnValue);
    }

    @Override
    public void nullSafeSet(PreparedStatement st, AccountRole value, int index, SharedSessionContractImplementor session) throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
        } else {
            st.setObject(index, value.name(), Types.OTHER);
        }
    }

    @Override
    public AccountRole deepCopy(AccountRole value) {
        return value;
    }

    @Override
    public boolean isMutable() {
        return false;
    }

    @Override
    public Serializable disassemble(AccountRole value) {
        return value;
    }

    @Override
    public AccountRole assemble(Serializable cached, Object owner) {
        return (AccountRole) cached;
    }

    @Override
    public AccountRole replace(AccountRole original, AccountRole target, Object owner) {
        return original;
    }
}
