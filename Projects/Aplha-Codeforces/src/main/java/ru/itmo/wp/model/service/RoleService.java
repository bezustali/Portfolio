package ru.itmo.wp.model.service;

import ru.itmo.wp.model.domain.*;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.RoleRepository;
import ru.itmo.wp.model.repository.impl.RoleRepositoryImpl;

public class RoleService {
    private final RoleRepository roleRepository = new RoleRepositoryImpl();

    public void validateSet(User user, User target, String roleName) throws ValidationException {
        validateImpl(user, roleName);
        if (hasRole(target, roleName)) {
            throw new ValidationException("Target user already has role '" + roleName + "'.");
        }
    }

    public void validateRemove(User user, User target, String roleName) throws ValidationException {
        validateImpl(user, roleName);
        if (!hasRole(target, roleName)) {
            throw new ValidationException("Target user does not have role '" + roleName + "'.");
        }
    }

    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }

    public boolean hasRole(User user, String role) {
        if (user == null) {
            return false;
        }
        for (Role curRole : user.getRoles()) {
            if (curRole.getName().equals(role)) {
                return true;
            }
        }
        return false;
    }

    public void setRole(String roleName, long userId) {
        roleRepository.setRole(roleName, userId);
    }

    public void removeRole(String roleName, long userId) {
        roleRepository.removeRole(roleName, userId);
    }

    private void validateImpl(User user, String roleName) throws ValidationException {
        if (!hasPrivilege(user, Privileges.MANAGE_USERS)) {
            throw new ValidationException("You do not have the privilege to set roles.");
        }
        if (!isValidRoleName(roleName)) {
            throw new ValidationException("Role name is not valid.");
        }
    }

    public boolean hasPrivilege(User user, String privilegeName) {
        if (user == null) {
            return false;
        }
        for (Role role : user.getRoles()) {
            for (Privilege privilege : role.getPrivileges()) {
                if (privilege.getName().equals(privilegeName)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isValidRoleName(String roleName) {
        return Roles.USER.equals(roleName) || Roles.ADMIN.equals(roleName);
    }
}
