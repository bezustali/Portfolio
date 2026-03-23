package ru.itmo.wp.web.page;

import com.google.common.base.Strings;
import ru.itmo.wp.model.domain.Roles;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.service.ArticleService;
import ru.itmo.wp.model.service.PrivilegeService;
import ru.itmo.wp.model.service.RoleService;
import ru.itmo.wp.model.service.UserService;
import ru.itmo.wp.web.exception.RedirectException;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class Page {
    protected final UserService userService = new UserService();
    protected final ArticleService articleService = new ArticleService();
    protected final PrivilegeService privilegeService = new PrivilegeService();
    protected final RoleService roleService = new RoleService();
    protected HttpServletRequest request;

    protected void before(HttpServletRequest request, Map<String, Object> view) {
        this.request = request;
        request.getSession().removeAttribute("admin");
        putUser(view);
        putMessage(view);
    }

    protected void action(Map<String, Object> view) {
        // No operations
    }

    protected void after(Map<String, Object> view) {
        // No operations
    }

    protected void setMessage(String message) {
        request.getSession().setAttribute("message", message);
    }

    protected void setUser(User user) {
        request.getSession().setAttribute("user", user);
    }

    protected User getUser() {
        return (User) request.getSession().getAttribute("user");
    }

    protected void redirectIfUnidentified(User user) {
        if (user == null) {
            throw new RedirectException("/index");
        }
    }

    private void putUser(Map<String, Object> view) {
        User user = getUser();
        if (user != null) {
            user = userService.find(user.getId()); // во время сессии изменилось
            request.getSession().setAttribute("user", user);
            view.put("user", user);
        }
        if (roleService.hasRole(user, Roles.ADMIN)) {
            view.put("admin", true);
        }
    }

    private void putMessage(Map<String, Object> view) {
        String message = (String) request.getSession().getAttribute("message");
        if (!Strings.isNullOrEmpty(message)) {
            view.put("message", message);
            request.getSession().removeAttribute("message");
        }
    }

}
