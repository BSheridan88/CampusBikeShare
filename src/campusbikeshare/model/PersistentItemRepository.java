package campusbikeshare.model;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class PersistentItemRepository implements ItemRepository {

    private static final String SETTINGS_FILE = "db.properties";

    private String url;                  
    private String user;
    private String password;
    private boolean tableReady = false;  


    @Override
    public List<Item> findAll() {
        List<Item> bikes = new ArrayList<>();
        String sql = "SELECT * FROM BikeShare ORDER BY ID";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bikes.add(toItem(rs));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load bikes from the database.", e);
        }

        return bikes;          
    }

    @Override
    public Item findById(int id) {
        String sql = "SELECT * FROM BikeShare WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toItem(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to find bike #" + id + ".", e);
        }

        return null;            
    }

    @Override
    public Item save(Item bike) {
        if (bike == null) {
            throw new IllegalArgumentException("Cannot save a null bike.");
        }

        if (bike.getId() == 0) {
            insertBike(bike);
        } else {
            updateBike(bike);
        }

        return bike;
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM BikeShare WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();  // 0 rows deleted is not an error

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete bike #" + id + ".", e);
        }
    }


    private void insertBike(Item bike) {
        String sql = "INSERT INTO BikeShare (ID, Tag, Model, HourlyRate, Available) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int newId = getNextId(conn);
            bike.setId(newId);

            ps.setInt(1, newId);
            ps.setString(2, bike.getTag());
            ps.setString(3, bike.getModel());
            ps.setDouble(4, bike.getHourlyRate());
            ps.setInt(5, bike.isAvailable() ? 1 : 0);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save bike " + bike.getTag() + ".", e);
        }
    }

    private void updateBike(Item bike) {
        String sql = "UPDATE BikeShare SET Tag = ?, Model = ?, HourlyRate = ?, Available = ? "
                + "WHERE ID = ?";
        int rows;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bike.getTag());
            ps.setString(2, bike.getModel());
            ps.setDouble(3, bike.getHourlyRate());
            ps.setInt(4, bike.isAvailable() ? 1 : 0);
            ps.setInt(5, bike.getId());

            rows = ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update bike " + bike.getTag() + ".", e);
        }

        if (rows == 0) {
            // Same rule as InMemoryItemRepository: no bike has that id.
            throw new IllegalArgumentException("No bike with id " + bike.getId() + " to update.");
        }
    }


    private int getNextId(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT NVL(MAX(ID), 0) + 1 FROM BikeShare")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private Item toItem(ResultSet rs) throws SQLException {
        return new Item(
                rs.getInt("ID"),
                rs.getString("Tag"),
                rs.getString("Model"),
                rs.getDouble("HourlyRate"),
                rs.getInt("Available") == 1);
    }

    private Connection getConnection() throws SQLException {
        if (url == null) {
            loadSettings();
        }
        Connection conn = DriverManager.getConnection(url, user, password);
        if (!tableReady) {
            try {
                createTableIfMissing(conn);
            } catch (SQLException e) {
                conn.close();           
                throw e;
            }
            tableReady = true;
        }
        return conn;
    }

   
    private void loadSettings() throws SQLException {
        Properties settings = new Properties();
        try (FileInputStream in = new FileInputStream(SETTINGS_FILE)) {
            settings.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read " + SETTINGS_FILE
                    + ". Copy db.properties.example and fill it in.", e);
        }
        url = settings.getProperty("url");
        user = settings.getProperty("user");
        password = settings.getProperty("password");
        if (url == null || user == null || password == null) {
            url = null;                  
            throw new SQLException(SETTINGS_FILE + " must set url, user and password.");
        }
    }

   
    private void createTableIfMissing(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM user_tables WHERE table_name = 'BIKESHARE'")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;                  
            }
        }
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE BikeShare ("
                    + "ID NUMBER PRIMARY KEY, "
                    + "Tag VARCHAR2(20), "
                    + "Model VARCHAR2(100), "
                    + "HourlyRate NUMBER(5,2), "
                    + "Available NUMBER(1))");
        }
    }
}
