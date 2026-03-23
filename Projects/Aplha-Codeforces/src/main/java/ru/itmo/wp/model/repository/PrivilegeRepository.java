package ru.itmo.wp.model.repository;

import ru.itmo.wp.model.domain.Privilege;

public interface PrivilegeRepository {
    Privilege findByName(String name);
}
