import java.io.IOException;
import java.sql.*;
import java.util.Properties;

public class Database {

    public static void main(String[] args) throws IOException, SQLException {
        Properties properties = new Properties();   // tom låda för "namn=värde"

        // öppna filen från resources och häll innehållet i lådan
        properties.load(Database.class.getResourceAsStream("/database.properties"));

        System.out.println(properties.getProperty("url"));   // hämta ett värde

        String url = properties.getProperty("url");
        String user = properties.getProperty("user");
        String password = properties.getProperty("password");

        Connection connection = DriverManager.getConnection((url), (user), (password));
        System.out.println("Uppkopplad!");

        Statement statement = connection.createStatement();

        //statement.executeUpdate("INSERT INTO pokemon (name, type, height, weight ) values ('Pikachu', 'electric', 0.4, 6.0) ");
        //statement.executeUpdate("INSERT INTO users (name, email) values ('Robin', 'robin@badgehunter.com')");
        //catchPokemon(connection, "Lugia", "Psychic/Flying", 5.2, 216);
        //catchPokemon(connection, "Haunter", "Ghost", 1.6, 0.1);

        showPokemons(connection);
        showUsers(connection);
        showTallPokemons(connection);
        showTallAndLightPokemons(connection);
        searchForPokemon(connection, "pi");
        showNewestUser(connection);
        showOldestUsers(connection, 2);
        showPokemonTypes(connection);
        showTheLastLoggedInTrainersPokemon(connection);
    }

    static void catchPokemon(Connection connection, String name, String type, double height, double weight) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO pokemon (name, type, height, weight) VALUES (?, ?, ?, ?)");
        statement.setString(1, name);
        statement.setString(2, type);
        statement.setDouble(3, height);
        statement.setDouble(4, weight);
        statement.executeUpdate();
    }

    static void showPokemons(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM pokemon");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name") + " | " + result.getString("type")
                    + " | " + result.getDouble("height") + " M" + " | " + result.getDouble("weight") + " KG");
        }
    }

    static void showUsers(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM users");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name") + " | " + result.getString("email")
                    + " | " + result.getDate("created") + " | " + result.getDate("lastLogin"));
        }
    }

    static void showTallPokemons(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM pokemon WHERE height > 1");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name") + " | "
                    + result.getDouble("height") + " M");
        }
    }

    static void showTallAndLightPokemons(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM pokemon WHERE height > 1 AND weight < 10");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name") + " | "
                    + result.getDouble("height") + " M" + " | "
                    + result.getDouble("weight") + " KG");
        }
    }

    static void searchForPokemon(Connection connection, String name) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM pokemon WHERE name LIKE ?");
        statement.setString(1, name + "%");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name"));
        }
    }

    static void showNewestUser(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM users ORDER BY created DESC");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name") + " | "
                    + result.getDate("created") + " " + result.getTime("created"));
        }
    }

    static void showOldestUsers(Connection connection, int amount) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM users ORDER BY created ASC LIMIT ?");
        statement.setInt(1, amount);
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("name") + " | " +
                    result.getTimestamp("created"));
        }
    }

    static void showPokemonTypes(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT type, COUNT(*) AS amount, AVG(weight) AS avgWeight" +
                        " FROM pokemon GROUP BY type ORDER BY COUNT(*) DESC");
        ResultSet result = statement.executeQuery();
        while (result.next()) {
            System.out.println(result.getString("type") + " | " + result.getInt("amount") +
                    " | " + result.getDouble("avgWeight") + " KG");
        }
    }

    public static void showTheLastLoggedInTrainersPokemon(Connection connection) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM users" +
                        " ORDER BY lastLogin DESC" +
                        " LIMIT 1");
        ResultSet userName = statement.executeQuery();
        if (userName.next()) {
            int userID = userName.getInt("userID");
            PreparedStatement statement2 = connection.prepareStatement(
                    "SELECT name FROM pokemon" +
                            " WHERE pokemonID IN (SELECT pokemonID  FROM usersPokemon" +
                            " WHERE userID = ?)");
            statement2.setInt(1, userID);
            ResultSet result2 = statement2.executeQuery();
            while (result2.next()) {
                System.out.println(userName.getString("name") + " | " + result2.getString("name"));
            }
        }
    }

}