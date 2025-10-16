package team.five.evstationbasedrentalsystem.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;
import team.five.evstationbasedrentalsystem.enums.AccountRole;

import java.sql.SQLException;

@Converter(autoApply = true)
public class AccountRoleConverter implements AttributeConverter<AccountRole, Object> {

    @Override
    public Object convertToDatabaseColumn(AccountRole attribute) {
        if (attribute == null) {
            return null;
        }

        try {
            PGobject pgRole = new PGobject();
            pgRole.setType("accounts_role");
            pgRole.setValue(attribute.name());
            return pgRole;
        } catch (SQLException e) {
            throw new IllegalArgumentException("Failed to convert AccountRole to PostgreSQL enum", e);
        }
    }

    @Override
    public AccountRole convertToEntityAttribute(Object dbData) {
        if (dbData == null) {
            return null;
        }

        String value;
        if (dbData instanceof PGobject) {
            value = ((PGobject) dbData).getValue();
        } else {
            value = dbData.toString();
        }

        return AccountRole.valueOf(value);
    }
}
