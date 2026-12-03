package model;

public class Cliente extends Usuario {
    private String telefono;
    private String direccionPrincipal;
    private String ciudad;

    public Cliente(String id, String nombreCompleto, String correo, String password, String telefono, String direccionPrincipal) {
        this(id, nombreCompleto, correo, password, telefono, direccionPrincipal, "Bogotá D.C.");
    }

    public Cliente(String id, String nombreCompleto, String correo, String password, String telefono, String direccionPrincipal, String ciudad) {
        super(id, nombreCompleto, correo, password);
        this.telefono = telefono;
        this.direccionPrincipal = direccionPrincipal;
        this.ciudad = (ciudad == null || ciudad.trim().isEmpty()) ? "Bogotá D.C." : ciudad.trim();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccionPrincipal() { return direccionPrincipal; }
    public void setDireccionPrincipal(String direccionPrincipal) { this.direccionPrincipal = direccionPrincipal; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    @Override
    public String getRol() {
        return "CLIENTE";
    }
}
