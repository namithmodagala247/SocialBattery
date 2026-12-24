package com.socialbattery.dao;

import com.socialbattery.model.Battery;
import com.socialbattery.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BatteryDAO {

    public boolean createBattery(int userId) {

        String sql = """
                INSERT INTO batteries
                (user_id, social_energy, mental_energy, emotional_energy)
                VALUES (?, 100, 100, 100)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Battery getBattery(int userId) {

        String sql = """
                SELECT user_id,
                       social_energy,
                       mental_energy,
                       emotional_energy
                FROM batteries
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new Battery(
                            result.getInt("user_id"),
                            result.getDouble("social_energy"),
                            result.getDouble("mental_energy"),
                            result.getDouble("emotional_energy")
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateBattery(Battery battery) {

        String sql = """
                UPDATE batteries
                SET social_energy = ?,
                    mental_energy = ?,
                    emotional_energy = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDouble(
                    1,
                    battery.getSocialEnergy()
            );

            statement.setDouble(
                    2,
                    battery.getMentalEnergy()
            );

            statement.setDouble(
                    3,
                    battery.getEmotionalEnergy()
            );

            statement.setInt(
                    4,
                    battery.getUserId()
            );

            return statement.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}