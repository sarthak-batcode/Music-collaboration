package com.musiccollab.dao;

import com.musiccollab.model.Project;
import com.musiccollab.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {

    public int createProject(Project p) {

        String sql = "INSERT INTO projects (title, description, owner_id, deadline, status) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getTitle());
            ps.setString(2, p.getDescription());
            ps.setInt(3, p.getOwnerId());
            ps.setDate(4, p.getDeadline());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int projectId = keys.getInt(1);
                    // the owner is automatically a collaborator
                    addCollaborator(projectId, p.getOwnerId());
                    return projectId;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean addCollaborator(int projectId, int userId) {

        String sql = "INSERT IGNORE INTO project_collaborators (project_id, user_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(int projectId, String status) {

        String sql = "UPDATE projects SET status = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, projectId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Projects where the user is owner or collaborator. */
    public List<Project> getProjectsForUser(int userId) {

        List<Project> projects = new ArrayList<>();
        String sql = "SELECT DISTINCT p.*, u.name AS owner_name, "
                + "(SELECT GROUP_CONCAT(u2.name SEPARATOR ', ') "
                + "   FROM project_collaborators pc2 "
                + "   JOIN users u2 ON u2.id = pc2.user_id "
                + "  WHERE pc2.project_id = p.id) AS collaborators "
                + "FROM projects p "
                + "JOIN users u ON u.id = p.owner_id "
                + "LEFT JOIN project_collaborators pc ON pc.project_id = p.id "
                + "WHERE p.owner_id = ? OR pc.user_id = ? "
                + "ORDER BY p.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }

    public Project getProjectById(int id) {

        String sql = "SELECT p.*, u.name AS owner_name, "
                + "(SELECT GROUP_CONCAT(u2.name SEPARATOR ', ') "
                + "   FROM project_collaborators pc2 "
                + "   JOIN users u2 ON u2.id = pc2.user_id "
                + "  WHERE pc2.project_id = p.id) AS collaborators "
                + "FROM projects p JOIN users u ON u.id = p.owner_id WHERE p.id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProject(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** "My Space": projects this user created (they are the owner). */
    public List<Project> getProjectsOwnedBy(int userId) {
        return queryProjects(PROJECT_SELECT
                + "WHERE p.owner_id = ? ORDER BY p.id DESC", userId);
    }

    /** "My Space": projects owned by someone else where this user is a collaborator. */
    public List<Project> getProjectsCollaboratedBy(int userId) {
        return queryProjects(PROJECT_SELECT
                + "WHERE p.owner_id <> ? AND EXISTS (SELECT 1 FROM project_collaborators pc "
                + "WHERE pc.project_id = p.id AND pc.user_id = ?) ORDER BY p.id DESC", userId, userId);
    }

    private static final String PROJECT_SELECT =
            "SELECT p.*, u.name AS owner_name, "
            + "(SELECT GROUP_CONCAT(u2.name SEPARATOR ', ') "
            + "   FROM project_collaborators pc2 "
            + "   JOIN users u2 ON u2.id = pc2.user_id "
            + "  WHERE pc2.project_id = p.id) AS collaborators "
            + "FROM projects p JOIN users u ON u.id = p.owner_id ";

    private List<Project> queryProjects(String sql, int... params) {

        List<Project> projects = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }

    private Project mapProject(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setId(rs.getInt("id"));
        p.setTitle(rs.getString("title"));
        p.setDescription(rs.getString("description"));
        p.setOwnerId(rs.getInt("owner_id"));
        p.setOwnerName(rs.getString("owner_name"));
        Date deadline = rs.getDate("deadline");
        p.setDeadline(deadline);
        p.setStatus(rs.getString("status"));
        p.setCollaborators(rs.getString("collaborators"));
        return p;
    }
}
