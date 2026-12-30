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

        showPokemons(connection);
        showUsers(connection);
    }

    static void catchPokemon(Connection connection, String name, String type, double height, double weight) throws SQLException{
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
}