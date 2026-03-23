package ru.itmo.wp.model.repository;

import ru.itmo.wp.model.domain.Role;

public interface RoleRepository {
    Role findByName(String name);

    void setRole(String roleName, long userId);

    void removeRole(String roleName, long userId);
}
