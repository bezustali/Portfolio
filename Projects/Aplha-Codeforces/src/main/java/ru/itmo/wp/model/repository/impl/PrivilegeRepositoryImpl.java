package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.Privilege;
import ru.itmo.wp.model.exception.RepositoryException;
import ru.itmo.wp.model.repository.PrivilegeRepository;

import java.sql.*;

public class PrivilegeRepositoryImpl extends BaseRepositoryImpl<Privilege> implements PrivilegeRepository {
    @Override
    public Privilege findByName(String name) {
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM Privilege WHERE name = ?")) {
                statement.setString(1, name);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return toEntity(statement.getMetaData(), resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find Privilege " + name + ".", e);
        }
    }

    @Override
    protected Privilege toEntityImpl(ResultSetMetaData metaData, ResultSet resultSet) throws SQLException {
        Privilege privilege = new Privilege();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            switch (metaData.getColumnName(i)) {
                case "id":
                    privilege.setId(resultSet.getLong(i));
                    break;
                case "name":
                    privilege.setName(resultSet.getString(i));
                    break;
                default:
            }
        }
        return privilege;
    }

    @Override
    protected String getEntityName() {
        return "Privilege";
    }
}
