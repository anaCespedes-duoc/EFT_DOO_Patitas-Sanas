package cl.duoc.patitassanas.model;

import java.util.List;

public abstract class Mascota implements IClinicaAtencion {

    private static final List<String> ESTADOS_VALIDOS = List.of(
            "En espera", "En consulta", "En observación", "Alta médica"
    );

    private String codigoFicha;
    private String nombre;
    private int edad;
    private double peso;
    private String estado;
    private Tutor tutor;

    public Mascota(String codigoFicha, String nombre, int edad, double peso, String estado, Tutor tutor) {
        setCodigoFicha(codigoFicha);
        setNombre(nombre);
        setEdad(edad);
        setPeso(peso);
        setEstado(estado);
        setTutor(tutor);
    }

    public abstract String getTipo();

    public abstract double getCostoAtencion();

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public void setCodigoFicha(String codigoFicha) {
        if (codigoFicha == null || !codigoFicha.trim().toUpperCase().matches("VET-[A-Z]{3}\\d{3}")) {
            throw new IllegalArgumentException("El código de ficha debe tener formato VET-XXX000 (ej: VET-PER104).");
        }
        String limpio = codigoFicha.trim().toUpperCase();
        String tipo = getTipo();

        if ("Perro".equals(tipo) && !limpio.startsWith("VET-PER")) {
            throw new IllegalArgumentException("Para un Perro el código debe comenzar con VET-PER (ej: VET-PER104).");
        }
        if ("Gato".equals(tipo) && !(limpio.startsWith("VET-GAT") || limpio.startsWith("VET-CAT"))) {
            throw new IllegalArgumentException("Para un Gato el código debe comenzar con VET-GAT o VET-CAT (ej: VET-GAT029).");
        }
        this.codigoFicha = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la mascota es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 0 || edad > 30) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 30 años.");
        }
        this.edad = edad;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0.0 || peso > 100.0) {
            throw new IllegalArgumentException("El peso debe ser mayor a 0,0 y hasta 100,0 kg.");
        }
        this.peso = peso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        String estadoFinal = (estado == null || estado.trim().isEmpty()) ? "En espera" : estado.trim();
        if (!ESTADOS_VALIDOS.contains(estadoFinal)) {
            throw new IllegalArgumentException("Estado clínico no válido.");
        }
        this.estado = estadoFinal;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {
        if (tutor == null) {
            throw new IllegalArgumentException("La mascota debe tener un tutor asociado.");
        }
        this.tutor = tutor;
    }

    public String getNombreTutor() {
        return tutor.getNombreCompleto();
    }

    public String getRutTutor() {
        return tutor.getRut();
    }

    public String getTelefonoTutor() {
        return tutor.getTelefono();
    }

    public String getDetalleEspecifico() {
        if (this instanceof Perro p) {
            return p.getTamano() + (p.isVacunaAntirrabica() ? " | Vacuna al día" : " | Sin vacuna");
        } else if (this instanceof Gato g) {
            return g.getEstiloVida() + (g.isEsterilizado() ? " | Esterilizado" : " | No esterilizado");
        }
        return "";
    }
}