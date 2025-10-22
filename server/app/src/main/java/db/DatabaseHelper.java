package db;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import models.User;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:servidor.db";

    static {
        try (Connection conn = DriverManager.getConnection(URL)) {
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL UNIQUE,
                    senha TEXT NOT NULL,
                    is_admin BOOLEAN DEFAULT 0,
                    criado_em DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS tokens_invalidos (
                    token TEXT PRIMARY KEY,
                    invalidado_em DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);

            String checkAdmin = "SELECT COUNT(*) FROM usuarios WHERE nome = 'admin'";
            try (ResultSet rs = stmt.executeQuery(checkAdmin)) {
                if (rs.next() && rs.getInt(1) == 0) {
                    String insertAdmin = "INSERT INTO usuarios (nome, senha, is_admin) VALUES ('admin', 'admin', 1)";
                    stmt.executeUpdate(insertAdmin);
                }
            }

            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar o banco: " + e.getMessage());
        }
    }

    public static boolean saveUser(User u) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL)) {
            String checkQuery = "SELECT COUNT(*) FROM usuarios WHERE nome = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, u.getnome());
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return false; 
                }
            }

            String insertQuery = "INSERT INTO usuarios (nome, senha) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertQuery)) {
                ps.setString(1, u.getnome());
                ps.setString(2, u.getsenha());
                ps.executeUpdate();
            }

            return true;
        }
    }

    public static User getUserByName(String nome) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL)) {
            String query = "SELECT * FROM usuarios WHERE nome = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, nome);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id") + "");
                    u.setnome(rs.getString("nome"));
                    u.setsenha(rs.getString("senha"));
                    u.setIsAdmin(rs.getBoolean("is_admin"));
                    return u;
                }
            }
        }
        return null;
    }

    public static User getUserById(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL)) {
            String query = "SELECT * FROM usuarios WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id") + "");
                    u.setnome(rs.getString("nome"));
                    u.setsenha(rs.getString("senha"));
                    u.setIsAdmin(rs.getBoolean("is_admin"));
                    return u;
                }
            }
        }
        return null;
    }

    public static List<User> listAllUsers() throws SQLException {
        List<User> usuarios = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, nome, is_admin, senha FROM usuarios")) {

            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id") + "");
                u.setnome(rs.getString("nome"));
                u.setsenha(rs.getString("senha"));
                u.setIsAdmin(rs.getBoolean("is_admin"));
                usuarios.add(u);
            }
        }

        return usuarios;
    }

    public static boolean updateUserPassword(int id, String novaSenha) {
        String sql = "UPDATE usuarios SET senha = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, novaSenha);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar senha: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteUserById(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao excluir usuário: " + e.getMessage());
            return false;
        }
    }

    public static void invalidarToken(String token) {
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO tokens_invalidos (token) VALUES (?)")) {
            ps.setString(1, token);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao invalidar token: " + e.getMessage());
        }
    }

    public static boolean tokenInvalido(String token) {
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM tokens_invalidos WHERE token = ?")) {
            ps.setString(1, token);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Erro ao verificar token: " + e.getMessage());
            return true;
        }
    }


}