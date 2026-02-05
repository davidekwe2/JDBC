package fr.isen.java2.db.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import fr.isen.java2.db.entities.Genre;

public class GenreDao {

	public List<Genre> listGenres() {
		List<Genre> genres = new ArrayList<>();
		String sql = "SELECT * FROM genre";
		
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery(sql)) {
			
			while (resultSet.next()) {
				Integer id = resultSet.getInt("idgenre");
				String name = resultSet.getString("name");
				genres.add(new Genre(id, name));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error listing genres", e);
		}
		
		return genres;
	}

	public Genre getGenre(String name) {
		String sql = "SELECT * FROM genre WHERE name = ?";
		Genre genre = null;
		
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			
			statement.setString(1, name);
			
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					Integer id = resultSet.getInt("idgenre");
					String genreName = resultSet.getString("name");
					genre = new Genre(id, genreName);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error getting genre by name", e);
		}
		
		return genre;
	}

	public void addGenre(String name) {
		String sql = "INSERT INTO genre (name) VALUES(?)";
		
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			
			statement.setString(1, name);
			statement.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Error adding genre", e);
		}
	}
}
