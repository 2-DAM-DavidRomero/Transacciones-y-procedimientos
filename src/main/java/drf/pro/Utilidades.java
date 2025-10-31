package drf.pro;

import java.sql.*;

public class Utilidades {

    public static void crearProfesorYAsignatura(Connection conexion, Asignatura asignatura, Profesor profesor ){
        try {
            conexion.setAutoCommit(false);

            insertarAsignatura(conexion, asignatura);
            insertarProfesor(conexion, profesor, asignatura);

            conexion.commit();
            System.out.println("Transacción completada correctamente.");

        } catch (Exception e) {
            try {
                conexion.rollback();
                System.out.println("Error, transacción revertida.");
            } catch (Exception ex) {
                System.out.println("Error del error");
            }
        } finally {
            try {
                conexion.setAutoCommit(true);
            } catch (Exception e) {
                System.out.println("Error, autoCommit");
            }
        }

    }

    public static void funcionMatricularEstudiante(Connection conexion, Estudiante estudiante){
        try {
            if (sacarId(conexion,"estudiante","nombre",estudiante.getNombre(),"id_estudiante")==0) {
                String sql = "SELECT * FROM matricular_estudiante(?, ?, ?, ?)";
                PreparedStatement ps = conexion.prepareStatement(sql);
                ps.setString(1, estudiante.getNombre());
                ps.setString(2, estudiante.getApellido());
                ps.setDate(3, new Date(estudiante.getFecha_nacimiento().getTime()));
                ps.setInt(4, estudiante.getAnyo_curso());

                ResultSet rs = ps.executeQuery();


                rs.close();
                ps.close();
            }else {
                System.out.println("El estudiante ya exite");
            }
            int idEstudiante = sacarEstudiante(conexion, estudiante);
            sacarAsignaturasDeEstudiante(conexion,idEstudiante);
            sacarMascotaDeEstudiante(conexion,idEstudiante);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void procedimientoMatricularEstudiante(Connection conexion, Estudiante estudiante){
        try {
            if (sacarId(conexion,"estudiante","nombre",estudiante.getNombre(),"id_estudiante")==0) {
                CallableStatement cs = conexion.prepareCall(
                        "CALL crear_estudiante(?::varchar, ?::varchar, ?::date, ?::integer)"
                );
                cs.setString(1, estudiante.getNombre());
                cs.setString(2, estudiante.getApellido());
                cs.setDate(3, new Date(estudiante.getFecha_nacimiento().getTime()));
                cs.setInt(4, estudiante.getAnyo_curso());

                cs.execute();
                cs.close();

            }else {
                System.out.println("El estudiante ya exite");
            }
            int idEstudiante = sacarEstudiante(conexion,estudiante);
            sacarAsignaturasDeEstudiante(conexion,idEstudiante);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private static void insertarAsignatura(Connection conexion, Asignatura asignatura) throws SQLException{

        try (Statement st = conexion.createStatement()) {
            String consulta = String.format(
                    "INSERT INTO Asignatura (nombre_asignatura, aula, obligatoria) " +
                            "VALUES ('%s', '%s', %b)",
                    asignatura.getNombre_asignatura(), asignatura.getAula(), asignatura.getObligatoria()
            );
            int rs = st.executeUpdate(consulta);

            if (rs==1){
                System.out.println("Asignatura añadida con éxito");
            }
        }
    }

    private static void insertarProfesor(Connection conexion, Profesor profesor,Asignatura asignatura) throws SQLException{
        int idAsign = sacarId(conexion,"Asignatura","nombre_asignatura",asignatura.getNombre_asignatura(),"id_asignatura");
        try (Statement st = conexion.createStatement()) {
            String sql = "INSERT INTO Profesor (nombre, apellido, id_asignatura, fecha_inicio) " +
                    "VALUES ('" + profesor.getNombre() + "', '" + profesor.getApellido() + "', " +
                    idAsign + ", '" + profesor.getFechaInicio() + "')";
            int rs = st.executeUpdate(sql);

            if (rs==1){
                System.out.println("Profesor añadida con éxito");
            }
        }

    }

    private static int sacarId(Connection conexion, String tabla, String columnaBusqueda, String valorBusqueda, String columnaRetorno) {
        String consulta = String.format(
                "SELECT %s FROM %s WHERE %s = '%s'",
                columnaRetorno, tabla, columnaBusqueda, valorBusqueda
        );
        try (Statement st = conexion.createStatement()) {
            ResultSet rs = st.executeQuery(consulta);
            if (rs.next()) {
                return rs.getInt(columnaRetorno);
            } else {
                return 0;
            }
        } catch (SQLException e) {
            return 0;
        }
    }

    private static int sacarEstudiante(Connection conexion, Estudiante estudiante){
        String sqlEstudiante = String.format(
                "SELECT e.id_estudiante, e.nombre, e.apellido, e.fecha_nacimiento, e.anyo_curso, c.nombre_casa AS casa " +
                        "FROM Estudiante e " +
                        "LEFT JOIN Casa c ON e.id_casa = c.id_casa " +
                        "WHERE e.nombre = '%s' AND e.apellido = '%s';",
                estudiante.getNombre(), estudiante.getApellido()
        );

        int idEstudiante = 0;
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sqlEstudiante)) {
            if (rs.next()) {
                idEstudiante = rs.getInt("id_estudiante");
                System.out.println("ID: " + idEstudiante);
                System.out.println("Nombre: " + rs.getString("nombre"));
                System.out.println("Apellido: " + rs.getString("apellido"));
                System.out.println("Fecha nacimiento: " + rs.getDate("fecha_nacimiento"));
                System.out.println("Año curso: " + rs.getInt("anyo_curso"));
                System.out.println("Casa: " + rs.getString("casa"));
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return idEstudiante;
    }

    private static void sacarAsignaturasDeEstudiante(Connection conexion, int idEstudiante){
        String sqlAsignaturas = String.format(
                "SELECT a.nombre_asignatura, ea.calificacion " +
                        "FROM Estudiante_Asignatura ea " +
                        "JOIN Asignatura a ON ea.id_asignatura = a.id_asignatura " +
                        "WHERE ea.id_estudiante = %d;",
                idEstudiante
        );
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sqlAsignaturas)) {
            System.out.println("Asignaturas matriculadas:");
            while (rs.next()) {
                System.out.println("- " + rs.getString("nombre_asignatura") +
                        " | Calificación: " + rs.getInt("calificacion"));
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    private static void sacarMascotaDeEstudiante(Connection conexion, int idEstudiante){
        String sqlMascota = String.format(
                "SELECT nombre_mascota, especie FROM Mascota WHERE id_estudiante = %d;",
                idEstudiante
        );
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sqlMascota)) {
            while (rs.next()) {
                System.out.println("Mascota: " + rs.getString("nombre_mascota") + " (" + rs.getString("especie") + ")");
            }
        }catch (SQLException e){
            e.printStackTrace();
        }

    }
}