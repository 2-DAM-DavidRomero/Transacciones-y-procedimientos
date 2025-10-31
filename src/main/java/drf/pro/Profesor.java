package drf.pro;

import java.util.Date;

public class Profesor {
    private String nombre;
    private String apellido;
    private Date fechaInicio;

    public Profesor(String nombre, String apellido, Date fechaInicio) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaInicio = fechaInicio;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }
    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    @Override
    public String toString() {
        return "\nnombre='" + nombre + '\'' +
                "apellido='" + apellido + '\'' +
                "fechaInicio=" + fechaInicio;
    }
}
