package ru.itmo.wp.web.page;

import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.impl.ArticleRepositoryImpl;
import ru.itmo.wp.web.annotation.Json;
import ru.itmo.wp.web.exception.RedirectException;

import java.util.List;
import java.util.Map;

/**
 * @noinspection unused
 */
public class ArticlePage extends Page {
    @Override
    protected void action(Map<String, Object> view) {
        redirectIfUnidentified(getUser());
    }

    @Json
    private void add(Map<String, Object> view) throws ValidationException {
        User user = getUser();
        redirectIfUnidentified(user);

        Article article = new Article();
        article.setUserId(user.getId());
        article.setTitle(request.getParameter("title"));
        article.setText(request.getParameter("content"));
        article.setHidden(Boolean.parseBoolean(request.getParameter("hidden")));
        articleService.validate(article);
        articleService.save(article);

        setMessage("Your article was successfully published.");
        throw new RedirectException("/index");
    }

    @Json
    private void findAll(Map<String, Object> view) {
        List<Article> articles = articleService.findAll();
        view.put("articles", articles);
    }
}
