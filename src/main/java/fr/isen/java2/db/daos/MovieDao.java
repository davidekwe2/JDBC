package fr.isen.java2.db.daos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDao {

	public List<Movie> listMovies() {
		List<Movie> movies = new ArrayList<>();
		String sql = "SELECT * FROM movie JOIN genre ON movie.genre_id = genre.idgenre";
		
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery(sql)) {
			
			while (resultSet.next()) {
				movies.add(mapResultSetToMovie(resultSet));
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error listing movies", e);
		}
		
		return movies;
	}

	public List<Movie> listMoviesByGenre(String genreName) {
		List<Movie> movies = new ArrayList<>();
		String sql = "SELECT * FROM movie JOIN genre ON movie.genre_id = genre.idgenre WHERE genre.name = ?";
		
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			
			statement.setString(1, genreName);
			
			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					movies.add(mapResultSetToMovie(resultSet));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error listing movies by genre", e);
		}
		
		return movies;
	}

	public Movie addMovie(Movie movie) {
		String sql = "INSERT INTO movie (title, release_date, genre_id, duration, director, summary) VALUES(?,?,?,?,?,?)";
		
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			
			statement.setString(1, movie.getTitle());
			if (movie.getReleaseDate() != null) {
				statement.setDate(2, Date.valueOf(movie.getReleaseDate()));
			} else {
				statement.setDate(2, null);
			}
			statement.setInt(3, movie.getGenre().getId());
			if (movie.getDuration() != null) {
				statement.setInt(4, movie.getDuration());
			} else {
				statement.setNull(4, java.sql.Types.INTEGER);
			}
			statement.setString(5, movie.getDirector());
			statement.setString(6, movie.getSummary());
			
			statement.executeUpdate();
			
			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					Integer generatedId = generatedKeys.getInt(1);
					return new Movie(generatedId, movie.getTitle(), movie.getReleaseDate(), 
							movie.getGenre(), movie.getDuration(), movie.getDirector(), movie.getSummary());
				} else {
					throw new SQLException("Creating movie failed, no ID obtained.");
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Error adding movie", e);
		}
	}
	
	private Movie mapResultSetToMovie(ResultSet resultSet) throws SQLException {
		Integer id = resultSet.getInt("idmovie");
		String title = resultSet.getString("title");
		
		LocalDate releaseDate = null;
		Timestamp timestamp = resultSet.getTimestamp("release_date");
		if (timestamp != null) {
			releaseDate = timestamp.toLocalDateTime().toLocalDate();
		}
		
		Integer genreId = resultSet.getInt("idgenre");
		String genreName = resultSet.getString("name");
		Genre genre = new Genre(genreId, genreName);
		
		Integer duration = resultSet.getInt("duration");
		if (resultSet.wasNull()) {
			duration = null;
		}
		
		String director = resultSet.getString("director");
		String summary = resultSet.getString("summary");
		
		return new Movie(id, title, releaseDate, genre, duration, director, summary);
	}
}
