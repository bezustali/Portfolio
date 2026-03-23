package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.Role;
import ru.itmo.wp.model.domain.Roles;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.service.UserService;
import ru.itmo.wp.web.annotation.Json;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @noinspection unused
 */
public class RegisterPage extends Page {

    @Json
    private void register(Map<String, Object> view) throws ValidationException {
        User user = new User();
        user.setLogin(request.getParameter("login"));
        String password = request.getParameter("password");

        userService.validateRegistration(user, password);
        Role default_user = roleService.findByName(Roles.USER);
        user.setRoles(List.of(default_user));
        userService.register(user, password);

        setUser(user);
        setMessage("You are successfully registered!");
        throw new RedirectException("/index");
    }
}
