package com.musiccollab.dao;

import com.musiccollab.model.Activity;
import com.musiccollab.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ActivityDAO {

    public void log(int userId, String message) {

        String sql = "INSERT INTO activity_log (user_id, message) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, message);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Most recent activities across the whole platform (admin monitoring). */
    public List<Activity> getRecent(int limit) {

        List<Activity> list = new ArrayList<>();
        String sql = "SELECT a.*, u.name AS user_name FROM activity_log a "
                + "LEFT JOIN users u ON u.id = a.user_id "
                + "ORDER BY a.id DESC LIMIT ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapActivity(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Notifications for a musician: recent activity on projects they belong to. */
    public List<Activity> getNotificationsForUser(int userId, int limit) {

        List<Activity> list = new ArrayList<>();
        String sql = "SELECT a.*, u.name AS user_name FROM activity_log a "
                + "LEFT JOIN users u ON u.id = a.user_id "
                + "WHERE a.user_id IN "
                + "(SELECT pc2.user_id FROM project_collaborators pc1 "
                + " JOIN project_collaborators pc2 ON pc1.project_id = pc2.project_id "
                + " WHERE pc1.user_id = ?) "
                + "ORDER BY a.id DESC LIMIT ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapActivity(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Activity mapActivity(ResultSet rs) throws SQLException {
        Activity a = new Activity();
        a.setId(rs.getInt("id"));
        a.setUserId(rs.getInt("user_id"));
        a.setUserName(rs.getString("user_name"));
        a.setMessage(rs.getString("message"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }
}
