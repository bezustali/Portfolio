package ru.itmo.wp.model.service;

import ru.itmo.wp.model.domain.Privilege;
import ru.itmo.wp.model.domain.Role;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.repository.PrivilegeRepository;
import ru.itmo.wp.model.repository.impl.PrivilegeRepositoryImpl;

public class PrivilegeService {
    private final PrivilegeRepository privilegeRepository = new PrivilegeRepositoryImpl();

    public Privilege findByName(String name) {
        return privilegeRepository.findByName(name);
    }
}
