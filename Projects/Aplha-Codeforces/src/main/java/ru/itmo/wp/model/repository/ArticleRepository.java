package ru.itmo.wp.model.repository;

import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.repository.impl.ArticleRepositoryImpl;

import java.util.List;

public interface ArticleRepository {
    void save(Article article);

    List<Article> findAll();

    List<Article> findByUserId(long id);

    Article find(long id);

    void setHidden(long id, boolean hidden);
}
