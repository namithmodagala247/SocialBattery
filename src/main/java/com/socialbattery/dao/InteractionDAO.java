package com.socialbattery.dao;

import com.socialbattery.model.Interaction;
import com.socialbattery.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class InteractionDAO {

    public boolean save(Interaction interaction) {

        String sql = """
                INSERT INTO interactions
                (
                    user_id,
                    type,
                    intensity,
                    duration_minutes,
                    social_effect,
                    mental_effect,
                    emotional_effect,
                    mood_rating
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(
                    1,
                    interaction.getUserId()
            );

            statement.setString(
                    2,
                    interaction.getType()
            );

            statement.setInt(
                    3,
                    interaction.getIntensity()
            );

            statement.setInt(
                    4,
                    interaction.getDuration()
            );

            statement.setDouble(
                    5,
                    interaction.getSocialEffect()
            );

            statement.setDouble(
                    6,
                    interaction.getMentalEffect()
            );

            statement.setDouble(
                    7,
                    interaction.getEmotionalEffect()
            );

            statement.setInt(
                    8,
                    interaction.getMoodRating()
            );

            return statement.executeUpdate() == 1;

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }
    public java.util.List<Interaction> getHistory(int userId) {

    java.util.List<Interaction> history =
            new java.util.ArrayList<>();

    String sql = """
            SELECT id,
                   user_id,
                   type,
                   intensity,
                   duration_minutes,
                   social_effect,
                   mental_effect,
                   emotional_effect,
                   mood_rating
            FROM interactions
            WHERE user_id = ?
            ORDER BY occurred_at DESC
            """;

    try (Connection connection =
                 DBConnection.getConnection();

         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, userId);

        try (java.sql.ResultSet result =
                     statement.executeQuery()) {

            while (result.next()) {

                Interaction interaction =
                        new Interaction();

                interaction.setId(
                        result.getInt("id")
                );

                interaction.setUserId(
                        result.getInt("user_id")
                );

                interaction.setType(
                        result.getString("type")
                );

                interaction.setIntensity(
                        result.getInt("intensity")
                );

                interaction.setDuration(
                        result.getInt("duration_minutes")
                );

                interaction.setSocialEffect(
                        result.getDouble("social_effect")
                );

                interaction.setMentalEffect(
                        result.getDouble("mental_effect")
                );

                interaction.setEmotionalEffect(
                        result.getDouble("emotional_effect")
                );

                interaction.setMoodRating(
                        result.getInt("mood_rating")
                );

                history.add(interaction);
            }
        }

    } catch (Exception e) {

        e.printStackTrace();
    }

    return history;
}
public double[] getPersonalAverageEffect(
        int userId,
        String type) {

    String sql = """
            SELECT
                AVG(social_effect) AS avg_social,
                AVG(mental_effect) AS avg_mental,
                AVG(emotional_effect) AS avg_emotional,
                COUNT(*) AS total
            FROM interactions
            WHERE user_id = ?
              AND type = ?
            """;

    try (Connection connection =
                 DBConnection.getConnection();

         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, userId);
        statement.setString(2, type);

        try (ResultSet result =
                     statement.executeQuery()) {

            if (result.next()) {

                int total =
                        result.getInt("total");

                if (total > 0) {

                    return new double[]{
                            result.getDouble("avg_social"),
                            result.getDouble("avg_mental"),
                            result.getDouble("avg_emotional"),
                            total
                    };
                }
            }

        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return new double[]{
            0,
            0,
            0,
            0
    };
}
}