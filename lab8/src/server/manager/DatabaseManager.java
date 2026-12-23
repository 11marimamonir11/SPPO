package server.manager;

import common.model.Car;
import common.model.Coordinates;
import common.model.HumanBeing;
import common.model.Mood;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import server.util.PasswordHasher;

public class DatabaseManager {
    private final Connection connection;

    public DatabaseManager(String url, String user, String pass) throws SQLException {
        this.connection = DriverManager.getConnection(url, user, pass);
        System.out.println("DEBUG: Connected to database: " + this.connection.getMetaData().getURL());
    }

    public synchronized boolean authenticate(String username, String password) throws SQLException {
        String hashedPass = PasswordHasher.hash(password);
        String checkQuery = "SELECT id FROM users WHERE username = ?";
        PreparedStatement checkPs = this.connection.prepareStatement(checkQuery);
        checkPs.setString(1, username);
        ResultSet rs = checkPs.executeQuery();
        if (rs.next()) {
            String loginQuery = "SELECT id FROM users WHERE username = ? AND password_hash = ?";
            PreparedStatement loginPs = this.connection.prepareStatement(loginQuery);
            loginPs.setString(1, username);
            loginPs.setString(2, hashedPass);
            return loginPs.executeQuery().next();
        } else {
            String regQuery = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
            PreparedStatement regPs = this.connection.prepareStatement(regQuery);
            regPs.setString(1, username);
            regPs.setString(2, hashedPass);
            regPs.executeUpdate();
            return true;
        }
    }

    public synchronized HumanBeing insertHumanBeing(HumanBeing hb, String username) throws SQLException {
        String query = "INSERT INTO human_beings (name, x, y, creation_date, real_hero, has_toothpick, impact_speed, soundtrack_name, minutes_of_waiting, mood, car_name, car_cool, owner_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, (SELECT id FROM users WHERE username = ?)) RETURNING id";
        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setString(1, hb.name());
        ps.setInt(2, hb.coordinates().x());
        ps.setInt(3, hb.coordinates().y());
        ps.setDate(4, Date.valueOf(LocalDate.now()));
        ps.setBoolean(5, hb.realHero());
        if (hb.hasToothpick() == null) {
            ps.setNull(6, 16);
        } else {
            ps.setBoolean(6, hb.hasToothpick());
        }

        ps.setDouble(7, hb.impactSpeed());
        ps.setString(8, hb.soundtrackName());
        if (hb.minutesOfWaiting() == null) {
            ps.setNull(9, 4);
        } else {
            ps.setInt(9, hb.minutesOfWaiting());
        }

        ps.setString(10, hb.mood().toString());
        if (hb.car() == null) {
            ps.setNull(11, 12);
            ps.setNull(12, 16);
        } else {
            ps.setString(11, hb.car().name());
            if (hb.car().cool() == null) {
                ps.setNull(12, 16);
            } else {
                ps.setBoolean(12, hb.car().cool());
            }
        }

        ps.setString(13, username);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            int generatedId = rs.getInt(1);
            return new HumanBeing(generatedId, hb.name(), hb.coordinates(), LocalDate.now(), hb.realHero(), hb.hasToothpick(), hb.impactSpeed(), hb.soundtrackName(), hb.minutesOfWaiting(), hb.mood(), hb.car(), username);
        } else {
            throw new SQLException("Failed to insert HumanBeing.");
        }
    }

    public synchronized boolean updateHumanBeing(int id, HumanBeing hb, String username) throws SQLException {
        String query = "UPDATE human_beings SET name=?, x=?, y=?, real_hero=?, has_toothpick=?, impact_speed=?, soundtrack_name=?, minutes_of_waiting=?, mood=?, car_name=?, car_cool=? WHERE id=? AND owner_id = (SELECT id FROM users WHERE username = ?)";
        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setString(1, hb.name());
        ps.setInt(2, hb.coordinates().x());
        ps.setInt(3, hb.coordinates().y());
        ps.setBoolean(4, hb.realHero());
        if (hb.hasToothpick() == null) {
            ps.setNull(5, 16);
        } else {
            ps.setBoolean(5, hb.hasToothpick());
        }

        ps.setDouble(6, hb.impactSpeed());
        ps.setString(7, hb.soundtrackName());
        if (hb.minutesOfWaiting() == null) {
            ps.setNull(8, 4);
        } else {
            ps.setInt(8, hb.minutesOfWaiting());
        }

        ps.setString(9, hb.mood().toString());
        if (hb.car() == null) {
            ps.setNull(10, 12);
            ps.setNull(11, 16);
        } else {
            ps.setString(10, hb.car().name());
            if (hb.car().cool() == null) {
                ps.setNull(11, 16);
            } else {
                ps.setBoolean(11, hb.car().cool());
            }
        }

        ps.setInt(12, id);
        ps.setString(13, username);
        return ps.executeUpdate() > 0;
    }

    public synchronized boolean deleteHumanBeing(int id, String username) throws SQLException {
        String query = "DELETE FROM human_beings WHERE id = ? AND owner_id = (SELECT id FROM users WHERE username = ?)";
        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setInt(1, id);
        ps.setString(2, username);
        return ps.executeUpdate() > 0;
    }

    public synchronized int clearUserObjects(String username) throws SQLException {
        String query = "DELETE FROM human_beings WHERE owner_id = (SELECT id FROM users WHERE username = ?)";
        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setString(1, username);
        return ps.executeUpdate();
    }

    public synchronized boolean isOwner(int id, String username) throws SQLException {
        String query = "SELECT id FROM human_beings WHERE id = ? AND owner_id = (SELECT id FROM users WHERE username = ?)";
        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setInt(1, id);
        ps.setString(2, username);
        return ps.executeQuery().next();
    }

    public synchronized List<HumanBeing> loadAll() throws SQLException {
        List<HumanBeing> list = new ArrayList();
        String query = "SELECT h.*, u.username FROM human_beings h JOIN users u ON h.owner_id = u.id";
        Statement st = this.connection.createStatement();
        ResultSet rs = st.executeQuery(query);

        while(rs.next()) {
            HumanBeing hb = new HumanBeing(rs.getInt("id"), rs.getString("name"), new Coordinates(rs.getInt("x"), rs.getInt("y")), rs.getDate("creation_date").toLocalDate(), rs.getBoolean("real_hero"), rs.getObject("has_toothpick") != null ? rs.getBoolean("has_toothpick") : null, rs.getDouble("impact_speed"), rs.getString("soundtrack_name"), rs.getObject("minutes_of_waiting") != null ? rs.getInt("minutes_of_waiting") : null, Mood.valueOf(rs.getString("mood")), rs.getString("car_name") != null ? new Car(rs.getString("car_name"), rs.getBoolean("car_cool")) : null, rs.getString("username"));
            list.add(hb);
        }

        return list;
    }
}
