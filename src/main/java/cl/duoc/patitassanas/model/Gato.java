package cl.duoc.patitassanas.model;

public class Gato extends Mascota {
    private String estiloVida;
    private boolean esterilizado;

    public Gato() {
    }

    public Gato(String codigoFicha, String nombreMascota, int edad, double peso, String estado, Tutor tutor) {
        super(codigoFicha, nombreMascota, edad, peso, estado, tutor);
        setEstiloVida(estiloVida);
        esterilizado = esterilizado;
    }

    public boolean isEsterilizado() {
        return esterilizado;
    }

    public String getEstiloVida() {
        return estiloVida;
    }

    public void setEstiloVida(String estiloVida) {
        if  (estiloVida != null || estiloVida.trim().isEmpty()) {}
        this.estiloVida = estiloVida.trim();
    }

    @Override
    public double calcularCostoAtencion() {
        double costo = 18000;
        if (estiloVida != null || estiloVida.equalsIgnoreCase("Exterior")) {
            costo = costo +4000;
        }
        if (isEsterilizado()) {
            costo = costo -2000;
        }
        return costo;
    }

    @Override
    public String generarResumenClinico() {
        String resumen = "Gato: "+ getNombreMascota();
        if (estiloVida!=null || estiloVida.equalsIgnoreCase("Exterior")) {
            resumen= resumen + "Estilo exterior: reforzar desparasitación mensual. ";
        }else {
            resumen = resumen + "Estilo interior: mantener enriquecimiento ambiental y control de peso. ";
        }

        if (isEsterilizado()) {
            resumen = resumen + "Paciente esterilizado (descuento aplicado).";
        }else{
            resumen = resumen + "Se sugiere programar evaluación de esterilización.";
        }
        return resumen;
    }
}
