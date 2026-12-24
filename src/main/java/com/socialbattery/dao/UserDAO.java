package com.socialbattery.dao;

import com.socialbattery.model.User;
import com.socialbattery.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class UserDAO {

    public boolean register(User user) {

        String sql = """
                INSERT INTO users (name, email, password_hash)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());

            int rows = statement.executeUpdate();

            if (rows == 1) {

                try (ResultSet keys =
                             statement.getGeneratedKeys()) {

                    if (keys.next()) {
                        user.setId(keys.getInt(1));
                    }
                }

                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public User findByEmail(String email) {

    String sql = """
            SELECT id, name, email, password_hash
            FROM users
            WHERE email = ?
            """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, email);

        try (ResultSet result =
                     statement.executeQuery()) {

            if (result.next()) {

                User user = new User();

                user.setId(result.getInt("id"));
                user.setName(result.getString("name"));
                user.setEmail(result.getString("email"));
                user.setPasswordHash(
                        result.getString("password_hash")
                );

                return user;
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return null;
}
}