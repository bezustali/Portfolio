package ru.itmo.wp.model.repository.impl;

import ru.itmo.wp.model.domain.Article;
import ru.itmo.wp.model.domain.User;
import ru.itmo.wp.model.exception.RepositoryException;
import ru.itmo.wp.model.repository.ArticleRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ArticleRepositoryImpl extends BaseRepositoryImpl<Article> implements ArticleRepository {

    @Override
    public List<Article> findAll() {
        List<Article> articles = new ArrayList<>();
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("SELECT a.id           AS id,\n" +
                    "       a.title        AS title,\n" +
                    "       a.text         AS text,\n" +
                    "       a.creationTime AS creationTime,\n" +
                    "       a.hidden       AS hidden,\n" +
                    "       u.id           AS userId,\n" +
                    "       u.login        AS userLogin,\n" +
                    "       u.creationTime AS userCreationTime\n" +
                    "FROM Article a\n" +
                    "         JOIN `User` u ON a.userId = u.id\n" +
                    "ORDER BY a.creationTime DESC\n")) {
                try (ResultSet resultSet = statement.executeQuery()) {
                    Article article;
                    while ((article = toEntity(statement.getMetaData(), resultSet)) != null) {
                        articles.add(article);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find " + getEntityName(), e);
        }
        return articles;
    }

    @Override
    public List<Article> findByUserId(long id) {
        List<Article> articles = new ArrayList<>();
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM Article WHERE userId = ? ORDER BY creationTime DESC")) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    Article article;
                    while ((article = toEntity(statement.getMetaData(), resultSet)) != null) {
                        articles.add(article);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't find articles written with userId: " + id, e);
        }
        return articles;
    }

    @Override
    public Article find(long id) {
        return findById(id);
    }

    @Override
    public void setHidden(long id, boolean hidden) {
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("UPDATE Article SET hidden = ? WHERE id = ?")) {
                statement.setBoolean(1, hidden);
                statement.setLong(2, id);
                if (statement.executeUpdate() != 1) {
                    throw new RepositoryException("Can't set hidden article with userId: " + id);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Can't set hidden article with userId: " + id, e);
        }
    }

    @Override
    public void save(Article article) {
        try (Connection connection = DATA_SOURCE.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO `Article` (userId, title, text, creationTime, hidden) VALUES (?,?,?,NOW(),?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                statement.setLong(1, article.getUserId());
                statement.setString(2, article.getTitle());
                statement.setString(3, article.getText());
                statement.setBoolean(4, article.isHidden());
                if (statement.executeUpdate() != 1) {
                    throw new RepositoryException("Failed to save article");
                }
                ResultSet generatedKeys = statement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    article.setId(generatedKeys.getLong(1));
                    article.setCreationTime(findById(article.getId()).getCreationTime());
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Failed to save article", e);
        }
    }

    @Override
    protected Article toEntityImpl(ResultSetMetaData metaData, ResultSet resultSet) throws SQLException {
        Article article = new Article();
        User user = new User();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            switch (metaData.getColumnLabel(i)) {
                case "id":
                    article.setId(resultSet.getLong(i));
                    break;
                case "title":
                    article.setTitle(resultSet.getString(i));
                    break;
                case "text":
                    article.setText(resultSet.getString(i));
                    break;
                case "creationTime":
                    article.setCreationTime(resultSet.getTimestamp(i));
                    break;
                case "hidden":
                    article.setHidden(resultSet.getBoolean(i));
                    break;
                case "userId":
                    article.setUserId(resultSet.getLong(i));
                    user.setId(resultSet.getLong(i));
                    break;
                case "userLogin":
                    user.setLogin(resultSet.getString(i));
                    break;
                case "userCreation":
                    user.setCreationTime(resultSet.getTimestamp(i));
                    break;
                default:

            }
        }
        article.setUser(user);
        return article;
    }

    @Override
    protected String getEntityName() {
        return "Article";
    }

}
