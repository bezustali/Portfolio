package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;

import java.util.Map;

public class MyArticlesPage extends Page {
    @Override
    protected void action(Map<String, Object> view) {
        User user = getUser();
        redirectIfUnidentified(user);

        view.put("articles", articleService.findByUserId(user.getId()));
    }

    private void setHidden(Map<String, Object> view) throws ValidationException {
        long articleId = Long.parseLong(request.getParameter("articleId"));
        Article article = articleService.find(articleId);
        articleService.validateAccess(article, getUser());

        boolean hidden = Boolean.parseBoolean(request.getParameter("hidden"));
        articleService.setHidden(articleId, hidden);
    }
}
