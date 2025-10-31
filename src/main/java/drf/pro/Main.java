package drf.pro;


import java.sql.Connection;
import java.util.Date;

public class Main {
    public static void main(String[] args) {
        Connection con = Conexion.getConexion();


        Asignatura asignatura1 = new Asignatura("Arte Muggle","Sala de los menesteres",true);
        Profesor profesor1 = new Profesor("Albus","Dumbledore",new Date(20, 0, 1));

        Utilidades.crearProfesorYAsignatura(con, asignatura1, profesor1);

        Asignatura asignatura2 = new Asignatura("Defensa Contra las Artes Oscuras","Torre norte",true);
        Profesor profesor2 = new Profesor("Minerva","McGonagall",new Date(40, 0, 1));

        Utilidades.crearProfesorYAsignatura(con, asignatura2, profesor2);


        Estudiante est1 = new Estudiante("Selena","Shade",4,new Date(107, 4, 23));

        Utilidades.funcionMatricularEstudiante(con,est1);


        Estudiante est2 = new Estudiante("Theo","Blackthorn",3,new Date(108, 9, 11));

        Utilidades.procedimientoMatricularEstudiante(con,est2);

    }
}