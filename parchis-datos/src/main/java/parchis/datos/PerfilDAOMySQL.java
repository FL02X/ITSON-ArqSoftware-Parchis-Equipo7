package parchis.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Todo el SQL de la tabla perfil vive aqui. PreparedStatement evita la inyeccion de SQL
 * y try-with-resources cierra la conexion aunque haya error.
 */
public class PerfilDAOMySQL implements IPerfilDAO {

    @Override
    public PerfilEntidad buscar(String nombre) throws PersistenciaException {
        String sql = "SELECT nombre, color_preferido, avatar, partidas_jugadas, partidas_ganadas "
                + "FROM perfil WHERE nombre = ?";
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new PerfilEntidad(rs.getString("nombre"), rs.getString("color_preferido"),
                        rs.getString("avatar"), rs.getInt("partidas_jugadas"), rs.getInt("partidas_ganadas"));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el perfil " + nombre, e);
        }
    }

    @Override
    public void guardar(PerfilEntidad p) throws PersistenciaException {
        String sql = "INSERT INTO perfil (nombre, color_preferido, avatar, partidas_jugadas, partidas_ganadas) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getColorPreferido());
            ps.setString(3, p.getAvatar());
            ps.setInt(4, p.getPartidasJugadas());
            ps.setInt(5, p.getPartidasGanadas());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el perfil " + p.getNombre(), e);
        }
    }

    @Override
    public void registrarPartida(String nombre, boolean gano) throws PersistenciaException {
        String sql = "UPDATE perfil SET partidas_jugadas = partidas_jugadas + 1, "
                + "partidas_ganadas = partidas_ganadas + ? WHERE nombre = ?";
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, gano ? 1 : 0);
            ps.setString(2, nombre);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el perfil " + nombre, null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar la partida de " + nombre, e);
        }
    }
}
