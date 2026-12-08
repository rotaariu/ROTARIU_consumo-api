import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PokemonDatabase {
    private static final String URL = "jdbc:sqlite:C:\\Users\\rotar\\Desktop\\ROTARIU_consumo-api\\pokedex.db";

    public PokemonDatabase() {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = """
                CREATE TABLE IF NOT EXISTS pokemon (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL UNIQUE,
                    type1 TEXT NOT NULL,
                    type2 TEXT
                )
                """;
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Errore inizializzazione database SQLite", e);
        }
    }

    public Optional<Pokemon> find(String query) {
        if(query==null || query.isBlank()) {
            return Optional.empty();
        }
        String normalized = query.trim().toLowerCase();
        boolean isId = normalized.chars().allMatch(Character::isDigit);

        String sql;
        if(isId) {
            sql = "SELECT id, name, type1, type2 FROM pokemon WHERE id = ?";
        } else {
            sql = "SELECT id, name, type1, type2 FROM pokemon WHERE LOWER(name) = ?";
        }

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (isId) {
                pstmt.setInt(1, Integer.parseInt(normalized));
            } else {
                pstmt.setString(1, normalized);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String t1 = rs.getString("type1");
                    String t2 = rs.getString("type2");

                    List<Type> typeList = new ArrayList<>();
                    if (t1 != null) typeList.add(new Type(new TypeInfo(t1)));
                    if (t2 != null && !t2.isBlank()) typeList.add(new Type(new TypeInfo(t2)));

                    return Optional.of(new Pokemon(id, name, typeList));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore lettura da SQLite", e);
        }
        return Optional.empty();
    }

    public void save(Pokemon pokemon) {
        String sql = """
                INSERT OR IGNORE INTO pokemon (id, name, type1, type2)
                VALUES (?, ?, ?, ?)
                """;
        try(Connection conn = DriverManager.getConnection(URL); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, pokemon.id());
            pstmt.setString(2, pokemon.name().toLowerCase());
            pstmt.setString(3, pokemon.type1());
            pstmt.setString(4, pokemon.type2());
            pstmt.executeUpdate();
        } catch(SQLException e) {
            throw new RuntimeException("Errore salvataggio su SQLite", e);
        }
    }
}
