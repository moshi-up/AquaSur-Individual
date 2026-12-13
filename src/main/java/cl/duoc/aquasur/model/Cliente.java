package cl.duoc.aquasur.model;

public class Cliente {

    private final String rut;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombres, String apellidos, String telefono, String correo) {
        if (rut == null || !rut.matches("[0-9]{7,8}-[0-9Kk]")) {
            throw new IllegalArgumentException("El RUT debe tener 7 u 8 dígitos, guion y un dígito o K.");
        }

        this.rut = rut.replace('k', 'K');
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getRut() {
        return rut;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return nombres + " " + apellidos + " (" + rut + ")";
    }
}
