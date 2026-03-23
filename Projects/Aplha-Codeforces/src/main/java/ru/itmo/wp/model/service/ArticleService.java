package ru.itmo.wp.model.service;

import com.google.common.base.Strings;
import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.ValidationException;
import ru.itmo.wp.model.repository.ArticleRepository;
import ru.itmo.wp.model.repository.impl.ArticleRepositoryImpl;

import java.util.List;

public class ArticleService {
    private final ArticleRepository articleRepository = new ArticleRepositoryImpl();
    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_CONTENT_LENGTH = Character.MAX_VALUE;

    public void validate(Article article) throws ValidationException {
        if (Strings.isNullOrEmpty(article.getTitle())) {
            throw new ValidationException("Title cannot be empty.");
        }
        if (Strings.isNullOrEmpty(article.getText())) {
            throw new ValidationException("Text cannot be empty.");
        }
        if (article.getTitle().length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("The title length cannot exceed " + MAX_TITLE_LENGTH + " characters.");
        }
        if (article.getText().length() > MAX_CONTENT_LENGTH) {
            throw new ValidationException("The text length cannot exceed " + MAX_CONTENT_LENGTH + " characters.");
        }
    }

    public void validateAccess(Article article, User user) throws ValidationException {
        if (user == null || article.getUserId() != user.getId()) {
            throw new ValidationException("Access denied.");
        }
    }

    public void setHidden(long id, boolean hidden) {
        articleRepository.setHidden(id, hidden);
    }

    public void save(Article article) {
        articleRepository.save(article);
    }

    public Article find(long id) {
        return articleRepository.find(id);
    }

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public List<Article> findByUserId(long id) {
        return articleRepository.findByUserId(id);
    }
}
