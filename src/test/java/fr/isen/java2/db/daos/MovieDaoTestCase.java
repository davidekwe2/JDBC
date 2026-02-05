package fr.isen.java2.db.daos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDaoTestCase {
	
	private final MovieDao movieDao = new MovieDao();
	
	@BeforeEach
	public void initDb() throws Exception {
		Connection connection = DataSourceFactory.getDataSource().getConnection();
		Statement stmt = connection.createStatement();
		stmt.executeUpdate(
				"CREATE TABLE IF NOT EXISTS genre (idgenre INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT , name VARCHAR(50) NOT NULL);");
		stmt.executeUpdate(
				"CREATE TABLE IF NOT EXISTS movie (\r\n"
				+ "  idmovie INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,\r\n" + "  title VARCHAR(100) NOT NULL,\r\n"
				+ "  release_date DATETIME NULL,\r\n" + "  genre_id INT NOT NULL,\r\n" + "  duration INT NULL,\r\n"
				+ "  director VARCHAR(100) NOT NULL,\r\n" + "  summary MEDIUMTEXT NULL,\r\n"
				+ "  CONSTRAINT genre_fk FOREIGN KEY (genre_id) REFERENCES genre (idgenre));");
		stmt.executeUpdate("DELETE FROM movie");
		stmt.executeUpdate("DELETE FROM genre");
		stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='movie'");
		stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='genre'");
		stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
		stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");
		stmt.executeUpdate("INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
				+ "VALUES (1, 'Title 1', '2015-11-26 12:00:00.000', 1, 120, 'director 1', 'summary of the first movie')");
		stmt.executeUpdate("INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
				+ "VALUES (2, 'My Title 2', '2015-11-14 12:00:00.000', 2, 114, 'director 2', 'summary of the second movie')");
		stmt.executeUpdate("INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
				+ "VALUES (3, 'Third title', '2015-12-12 12:00:00.000', 2, 176, 'director 3', 'summary of the third movie')");
		stmt.close();
		connection.close();
	}
	
	@Test
	public void shouldListMovies() {
		List<Movie> movies = movieDao.listMovies();
		assertThat(movies).hasSize(3);
		assertThat(movies).extracting("id", "title", "releaseDate", "genre.name", "duration", "director", "summary")
			.containsOnly(
				tuple(1, "Title 1", LocalDate.of(2015, 11, 26), "Drama", 120, "director 1", "summary of the first movie"),
				tuple(2, "My Title 2", LocalDate.of(2015, 11, 14), "Comedy", 114, "director 2", "summary of the second movie"),
				tuple(3, "Third title", LocalDate.of(2015, 12, 12), "Comedy", 176, "director 3", "summary of the third movie")
			);
	}
	
	@Test
	public void shouldListMoviesByGenre() {
		List<Movie> movies = movieDao.listMoviesByGenre("Comedy");
		assertThat(movies).hasSize(2);
		assertThat(movies).extracting("id", "title", "genre.name")
			.containsOnly(
				tuple(2, "My Title 2", "Comedy"),
				tuple(3, "Third title", "Comedy")
			);
		
		List<Movie> dramaMovies = movieDao.listMoviesByGenre("Drama");
		assertThat(dramaMovies).hasSize(1);
		assertThat(dramaMovies).extracting("id", "title", "genre.name")
			.containsOnly(tuple(1, "Title 1", "Drama"));
	}
	
	@Test
	public void shouldAddMovie() throws Exception {
		Genre genre = new Genre(1, "Drama");
		Movie movieToAdd = new Movie("New Movie", LocalDate.of(2020, 1, 15), genre, 90, "New Director", "New Summary");
		
		Movie addedMovie = movieDao.addMovie(movieToAdd);
		assertThat(addedMovie.getId()).isNotNull();
		assertThat(addedMovie.getTitle()).isEqualTo("New Movie");
		assertThat(addedMovie.getReleaseDate()).isEqualTo(LocalDate.of(2020, 1, 15));
		assertThat(addedMovie.getGenre().getId()).isEqualTo(1);
		assertThat(addedMovie.getGenre().getName()).isEqualTo("Drama");
		assertThat(addedMovie.getDuration()).isEqualTo(90);
		assertThat(addedMovie.getDirector()).isEqualTo("New Director");
		assertThat(addedMovie.getSummary()).isEqualTo("New Summary");
		
		Connection connection = DataSourceFactory.getDataSource().getConnection();
		Statement statement = connection.createStatement();
		ResultSet resultSet = statement.executeQuery("SELECT * FROM movie WHERE title='New Movie'");
		assertThat(resultSet.next()).isTrue();
		assertThat(resultSet.getInt("idmovie")).isEqualTo(addedMovie.getId());
		assertThat(resultSet.getString("title")).isEqualTo("New Movie");
		assertThat(resultSet.getInt("genre_id")).isEqualTo(1);
		assertThat(resultSet.getInt("duration")).isEqualTo(90);
		assertThat(resultSet.getString("director")).isEqualTo("New Director");
		assertThat(resultSet.getString("summary")).isEqualTo("New Summary");
		assertThat(resultSet.next()).isFalse();
		resultSet.close();
		statement.close();
		connection.close();
	}
}
