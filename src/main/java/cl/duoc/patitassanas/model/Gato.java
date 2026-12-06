package cl.duoc.patitassanas.model;

import java.util.List;

public class Gato extends Mascota {

    private static final List<String> ESTILOS_VALIDOS = List.of("Interior", "Exterior");

    private String estiloVida;
    private boolean esterilizado;

    public Gato(String codigoFicha, String nombre, int edad, double peso, String estado, Tutor tutor,
                String estiloVida, boolean esterilizado) {
        super(codigoFicha, nombre, edad, peso, estado, tutor);
        setEstiloVida(estiloVida);
        this.esterilizado = esterilizado;
    }

    @Override
    public String getTipo() {
        return "Gato";
    }

    @Override
    public double getCostoAtencion() {
        double total = 18000;
        if ("Exterior".equals(estiloVida)) {
            total += 4000;
        }
        if (esterilizado) {
            total -= 2000;
        }
        return total;
    }

    @Override
    public String generarResumenClinico() {
        String infoEst = esterilizado ? "Esterilizado." : "No esterilizado.";
        return "Gato (" + estiloVida + ") - " + infoEst;
    }

    public String getEstiloVida() {
        return estiloVida;
    }

    public void setEstiloVida(String estiloVida) {
        if (estiloVida == null || !ESTILOS_VALIDOS.contains(estiloVida.trim())) {
            throw new IllegalArgumentException("El estilo de vida del gato debe ser Interior o Exterior.");
        }
        this.estiloVida = estiloVida.trim();
    }

    public boolean isEsterilizado() {
        return esterilizado;
    }

    public void setEsterilizado(boolean esterilizado) {
        this.esterilizado = esterilizado;
    }
}
