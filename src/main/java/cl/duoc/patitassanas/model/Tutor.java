package cl.duoc.patitassanas.model;

public class Tutor {
    private String rut;
    private String nombreCompleto;
    private String telefono;


    public Tutor() {
    }

    public Tutor(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty() || !rut.contains("-")) {
           throw new IllegalArgumentException ("El Rut es obligatorio y debe contener guion. Ej: 12345678-9");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no debe quedar vacío");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty() || telefono.trim().length()!=9) {
            throw new IllegalArgumentException("El telefono es obligatorio y debe tener exactamente 9 dígitos");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + "("+rut+")";
    }
}
