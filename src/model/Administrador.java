package model;

public class Administrador extends Usuario {
    public Administrador(String id, String nombreCompleto, String correo, String password) {
        super(id, nombreCompleto, correo, password);
    }

    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }
}
