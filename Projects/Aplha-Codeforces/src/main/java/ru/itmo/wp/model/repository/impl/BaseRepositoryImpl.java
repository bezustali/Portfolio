package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.database.DatabaseUtils;
import ru.itmo.wp.model.domain.Privilege;
import ru.itmo.wp.model.domain.Role;
import ru.itmo.wp.model.exception.RepositoryException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseRepositoryImpl<E> {
    protected final DataSource DATA_SOURCE = DatabaseUtils.getDataSource();

    protected E findById(long id) {
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(String.format("SELECT * FROM `%s` WHERE id=?", getEntityName()))) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return toEntity(statement.getMetaData(), resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find " + getEntityName() + " with id: " + id, e);
        }
    }

    protected List<E> findAll(String orderBy) {
        List<E> entities = new ArrayList<>();
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(String.format("SELECT * FROM `%s` ORDER BY %s DESC", getEntityName(), orderBy))) {
                try (ResultSet resultSet = statement.executeQuery()) {
                    E entity;
                    while ((entity = toEntity(statement.getMetaData(), resultSet)) != null) {
                        entities.add(entity);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find " + getEntityName(), e);
        }
        return entities;
    }

    protected E toEntity(ResultSetMetaData metaData, ResultSet resultSet) throws SQLException {
        if (!resultSet.next()) {
            return null;
        }
        return toEntityImpl(metaData, resultSet);
    }

    protected List<Privilege> getPrivileges(long roleId) {
        List<Privilege> privileges = new ArrayList<>();
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("SELECT p.id, p.name FROM `Privilege` p " +
                    "JOIN `Role_Privilege` rp ON p.id = rp.privilegeId " +
                    "JOIN `Role` r ON rp.roleId = r.id WHERE r.id = ?")) {
                statement.setLong(1, roleId);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        Privilege p = new Privilege();
                        p.setId(rs.getLong("id"));
                        p.setName(rs.getString("name"));
                        privileges.add(p);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find privileges for Role with id: " + roleId + ".", e);
        }
        return privileges;
    }

    protected abstract E toEntityImpl(ResultSetMetaData metaData, ResultSet resultSet) throws SQLException;

    protected abstract String getEntityName();
}
