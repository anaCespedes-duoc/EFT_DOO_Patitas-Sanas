package cl.duoc.patitassanas.model;

import java.util.List;

public class Perro extends Mascota {

    private static final List<String> TAMANOS_VALIDOS = List.of("Pequeño", "Mediano", "Grande");

    private String tamano;
    private boolean vacunaAntirrabica;

    public Perro(String codigoFicha, String nombre, int edad, double peso, String estado, Tutor tutor,
                 String tamano, boolean vacunaAntirrabica) {
        super(codigoFicha, nombre, edad, peso, estado, tutor);
        setTamano(tamano);
        this.vacunaAntirrabica = vacunaAntirrabica;
    }

    @Override
    public String getTipo() {
        return "Perro";
    }

    @Override
    public double getCostoAtencion() {
        double total = 20000;
        if ("Grande".equals(tamano)) {
            total += 5000;
        }
        if (!vacunaAntirrabica) {
            total += 8000;
        }
        return total;
    }

    @Override
    public String generarResumenClinico() {
        String infoVacuna = vacunaAntirrabica ? "Vacuna antirrábica al día." : "Requiere vacuna antirrábica.";
        return "Perro (" + tamano + ") - " + infoVacuna;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null || !TAMANOS_VALIDOS.contains(tamano.trim())) {
            throw new IllegalArgumentException("El tamaño del perro debe ser Pequeño, Mediano o Grande.");
        }
        this.tamano = tamano.trim();
    }

    public boolean isVacunaAntirrabica() {
        return vacunaAntirrabica;
    }

    public void setVacunaAntirrabica(boolean vacunaAntirrabica) {
        this.vacunaAntirrabica = vacunaAntirrabica;
    }
}