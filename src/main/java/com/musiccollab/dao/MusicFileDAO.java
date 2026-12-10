package com.musiccollab.dao;

import com.musiccollab.model.MusicFile;
import com.musiccollab.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MusicFileDAO {

    private static final String BASE_SELECT =
            "SELECT f.*, u.name AS uploader_name, p.title AS project_title "
            + "FROM music_files f "
            + "JOIN users u ON u.id = f.uploader_id "
            + "JOIN projects p ON p.id = f.project_id ";

    public boolean saveFile(MusicFile f) {

        String sql = "INSERT INTO music_files (project_id, uploader_id, file_name, file_path, comments, status) "
                + "VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, f.getProjectId());
            ps.setInt(2, f.getUploaderId());
            ps.setString(3, f.getFileName());
            ps.setString(4, f.getFilePath());
            ps.setString(5, f.getComments());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Musician edits the comments/notes of a file. */
    public boolean updateComments(int fileId, String comments) {

        String sql = "UPDATE music_files SET comments = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, comments);
            ps.setInt(2, fileId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Admin moderation: APPROVED or REJECTED. */
    public boolean updateStatus(int fileId, String status) {

        String sql = "UPDATE music_files SET status = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, fileId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<MusicFile> getFilesForUserProjects(int userId) {

        List<MusicFile> files = new ArrayList<>();
        String sql = BASE_SELECT
                + "WHERE f.project_id IN "
                + "(SELECT project_id FROM project_collaborators WHERE user_id = ?) "
                + "ORDER BY f.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    files.add(mapFile(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return files;
    }

    /** "My Space": every file this user uploaded themselves. */
    public List<MusicFile> getFilesUploadedBy(int userId) {

        List<MusicFile> files = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE f.uploader_id = ? ORDER BY f.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    files.add(mapFile(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return files;
    }

    public List<MusicFile> getPendingFiles() {

        List<MusicFile> files = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE f.status = 'PENDING' ORDER BY f.id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                files.add(mapFile(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return files;
    }

    private MusicFile mapFile(ResultSet rs) throws SQLException {
        MusicFile f = new MusicFile();
        f.setId(rs.getInt("id"));
        f.setProjectId(rs.getInt("project_id"));
        f.setProjectTitle(rs.getString("project_title"));
        f.setUploaderId(rs.getInt("uploader_id"));
        f.setUploaderName(rs.getString("uploader_name"));
        f.setFileName(rs.getString("file_name"));
        f.setFilePath(rs.getString("file_path"));
        f.setComments(rs.getString("comments"));
        f.setStatus(rs.getString("status"));
        f.setUploadedAt(rs.getTimestamp("uploaded_at"));
        return f;
    }
}
