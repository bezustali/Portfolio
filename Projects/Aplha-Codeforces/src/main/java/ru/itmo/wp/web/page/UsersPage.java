package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.web.annotation.Json;

import java.util.Map;

/**
 * @noinspection unused
 */
public class UsersPage extends Page {

    @Json
    private void findAll(Map<String, Object> view) {
        view.put("users", userService.findAll());
    }

    @Json
    private void findUser(Map<String, Object> view) {
        view.put("user",
                userService.find(Long.parseLong(request.getParameter("userId"))));
    }

    @Json
    private void setRole(Map<String, Object> view) throws ValidationException {
        User user = getUser();
        if (user != null) {
            user = userService.find(user.getId()); // если изменят права во время текущей сессии
            long userId = Long.parseLong(request.getParameter("targetId"));
            User targetUser = userService.find(userId);
            String roleName = request.getParameter("role");

            roleService.validateSet(user, targetUser, roleName);
            roleService.setRole(roleName, userId);
        }
    }

    @Json
    private void removeRole(Map<String, Object> view) throws ValidationException {
        User user = getUser();
        if (user != null) {
            user = userService.find(user.getId());
            long userId = Long.parseLong(request.getParameter("targetId"));
            User targetUser = userService.find(userId);
            String roleName = request.getParameter("role");

            roleService.validateRemove(user, targetUser, roleName);
            roleService.removeRole(roleName, userId);
        }
    }
}
