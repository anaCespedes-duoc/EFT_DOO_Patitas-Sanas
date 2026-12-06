package cl.duoc.patitassanas.dao;

import cl.duoc.patitassanas.bbdd.ConexionBD;
import cl.duoc.patitassanas.bbdd.PersistenciaException;
import cl.duoc.patitassanas.model.Gato;
import cl.duoc.patitassanas.model.Mascota;
import cl.duoc.patitassanas.model.Perro;
import cl.duoc.patitassanas.model.Tutor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl {

    public List<Mascota> obtenerTodos() throws PersistenciaException {
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT m.codigo_ficha, m.tipo, m.nombre, m.edad, m.peso, m.estado, " +
                "m.tamano, m.vacuna_antirrabica, m.estilo_vida, m.esterilizado, " +
                "t.rut, t.nombre_completo, t.telefono " +
                "FROM mascota m INNER JOIN tutor t ON m.rut_tutor = t.rut";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Tutor tutor = new Tutor(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                String codigo = rs.getString("codigo_ficha");
                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                int edad = rs.getInt("edad");
                double peso = rs.getDouble("peso");
                String estado = rs.getString("estado");

                Mascota mascota;
                if ("Perro".equalsIgnoreCase(tipo)) {
                    mascota = new Perro(
                            codigo, nombre, edad, peso, estado, tutor,
                            rs.getString("tamano"),
                            rs.getBoolean("vacuna_antirrabica")
                    );
                } else {
                    mascota = new Gato(
                            codigo, nombre, edad, peso, estado, tutor,
                            rs.getString("estilo_vida"),
                            rs.getBoolean("esterilizado")
                    );
                }
                lista.add(mascota);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener las fichas clínicas desde la base de datos.", e);
        }
        return lista;
    }

    public void insertar(Mascota mascota) throws PersistenciaException {
        guardarTutorSiNoExiste(mascota.getTutor());

        int cantidadActual = contarMascotasPorTutor(mascota.getTutor().getRut());
        if (cantidadActual >= 3) {
            throw new PersistenciaException("Regla R2: El tutor " + mascota.getTutor().getNombreCompleto() +
                    " (" + mascota.getTutor().getRut() + ") ya alcanzó el límite máximo de 3 mascotas registradas.");
        }

        String sql = "INSERT INTO mascota (codigo_ficha, tipo, nombre, edad, peso, estado, rut_tutor, " +
                "tamano, vacuna_antirrabica, estilo_vida, esterilizado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mascota.getCodigoFicha());
            ps.setString(2, mascota.getTipo());
            ps.setString(3, mascota.getNombre());
            ps.setInt(4, mascota.getEdad());
            ps.setDouble(5, mascota.getPeso());
            ps.setString(6, mascota.getEstado());
            ps.setString(7, mascota.getTutor().getRut());

            if (mascota instanceof Perro p) {
                ps.setString(8, p.getTamano());
                ps.setBoolean(9, p.isVacunaAntirrabica());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.TINYINT);
            } else if (mascota instanceof Gato g) {
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.TINYINT);
                ps.setString(10, g.getEstiloVida());
                ps.setBoolean(11, g.isEsterilizado());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la ficha clínica en MySQL.", e);
        }
    }

    public void actualizarEstadoYDatos(Mascota mascota) throws PersistenciaException {
        guardarTutorSiNoExiste(mascota.getTutor());

        String sql = "UPDATE mascota SET nombre = ?, edad = ?, peso = ?, estado = ?, " +
                "tamano = ?, vacuna_antirrabica = ?, estilo_vida = ?, esterilizado = ? " +
                "WHERE codigo_ficha = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mascota.getNombre());
            ps.setInt(2, mascota.getEdad());
            ps.setDouble(3, mascota.getPeso());
            ps.setString(4, mascota.getEstado());

            if (mascota instanceof Perro p) {
                ps.setString(5, p.getTamano());
                ps.setBoolean(6, p.isVacunaAntirrabica());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.TINYINT);
            } else if (mascota instanceof Gato g) {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.TINYINT);
                ps.setString(7, g.getEstiloVida());
                ps.setBoolean(8, g.isEsterilizado());
            }

            ps.setString(9, mascota.getCodigoFicha());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la ficha clínica seleccionada.", e);
        }
    }

    public void eliminar(String codigoFicha) throws PersistenciaException {
        String sql = "DELETE FROM mascota WHERE codigo_ficha = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigoFicha);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la ficha clínica de la base de datos.", e);
        }
    }

    private void guardarTutorSiNoExiste(Tutor tutor) throws PersistenciaException {
        String sql = "INSERT INTO tutor (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tutor.getRut());
            ps.setString(2, tutor.getNombreCompleto());
            ps.setString(3, tutor.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar o actualizar los datos del tutor.", e);
        }
    }

    public Tutor buscarTutorPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM tutor WHERE rut = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Tutor(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el tutor en la base de datos.", e);
        }
        return null;
    }

    public int contarMascotasPorTutor(String rut) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM mascota WHERE rut_tutor = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las mascotas del tutor.", e);
        }
        return 0;
    }
}
