package com.musiccollab.dao;

import com.musiccollab.model.PortfolioItem;
import com.musiccollab.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PortfolioDAO {

    public boolean addItem(PortfolioItem item) {

        String sql = "INSERT INTO portfolio_items (musician_id, type, title, genre, release_year, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getMusicianId());
            ps.setString(2, item.getType());
            ps.setString(3, item.getTitle());
            ps.setString(4, item.getGenre());
            ps.setInt(5, item.getReleaseYear());
            ps.setString(6, item.getDescription());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateItem(PortfolioItem item) {

        String sql = "UPDATE portfolio_items SET type = ?, title = ?, genre = ?, "
                + "release_year = ?, description = ? WHERE id = ? AND musician_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, item.getType());
            ps.setString(2, item.getTitle());
            ps.setString(3, item.getGenre());
            ps.setInt(4, item.getReleaseYear());
            ps.setString(5, item.getDescription());
            ps.setInt(6, item.getId());
            ps.setInt(7, item.getMusicianId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteItem(int id, int musicianId) {

        String sql = "DELETE FROM portfolio_items WHERE id = ? AND musician_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, musicianId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<PortfolioItem> getItemsForMusician(int musicianId) {

        List<PortfolioItem> items = new ArrayList<>();
        String sql = "SELECT * FROM portfolio_items WHERE musician_id = ? ORDER BY release_year DESC, id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, musicianId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PortfolioItem item = new PortfolioItem();
                    item.setId(rs.getInt("id"));
                    item.setMusicianId(rs.getInt("musician_id"));
                    item.setType(rs.getString("type"));
                    item.setTitle(rs.getString("title"));
                    item.setGenre(rs.getString("genre"));
                    item.setReleaseYear(rs.getInt("release_year"));
                    item.setDescription(rs.getString("description"));
                    items.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}
