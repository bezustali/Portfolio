package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.Privilege;
import ru.itmo.wp.model.domain.Role;
import ru.itmo.wp.model.exception.RepositoryException;
import ru.itmo.wp.model.repository.RoleRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoleRepositoryImpl extends BaseRepositoryImpl<Role> implements RoleRepository {
    @Override
    public Role findByName(String name) {
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM `Role` WHERE name = ?")) {
                statement.setString(1, name);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return toEntity(statement.getMetaData(), resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find role with name: " + name + ".", e);
        }
    }

    @Override
    public void setRole(String roleName, long userId) {
        Role role = findByName(roleName);
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO `User_Role` (`userId`, `roleId`) VALUES (?, ?)")) {
                statement.setLong(1, userId);
                statement.setLong(2, role.getId());
                if (statement.executeUpdate() != 1) {
                    throw new RepositoryException("Can't set role '" + roleName + "' for user with id: " + userId + ".");
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't set role '" + roleName + "' for user with id: " + userId + ".", e);
        }
    }

    @Override
    public void removeRole(String roleName, long userId) {
        Role role = findByName(roleName);
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM `User_Role` WHERE `userId` = ? AND `roleId` = ?")) {
                statement.setLong(1, userId);
                statement.setLong(2, role.getId());
                if (statement.executeUpdate() != 1) {
                    throw new RepositoryException("Can't remove role '" + roleName + "' for user with id: " + userId + ".");
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't remove role '" + roleName + "' for user with id: " + userId + ".", e);
        }
    }

    @Override
    protected Role toEntityImpl(ResultSetMetaData metaData, ResultSet resultSet) throws SQLException {
        Role role = new Role();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            switch (metaData.getColumnName(i)) {
                case "id":
                    role.setId(resultSet.getLong(i));
                    break;
                case "name":
                    role.setName(resultSet.getString(i));
                    break;
                default:
            }
        }
        role.setPrivileges(getPrivileges(role.getId()));
        return role;
    }

    @Override
    protected String getEntityName() {
        return "Role";
    }
}
