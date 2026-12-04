package cl.duoc.patitassanas.model;

public class Perro extends Mascota{
    private String tamano;
    private boolean vacunaAntirrabica;

    public Perro() {
    }

    public Perro(String codigoFicha, String nombreMascota, int edad, double peso, String estado, Tutor tutor, String tamano, boolean vacunaAntirrabica) {
        super(codigoFicha, nombreMascota, edad, peso, estado, tutor);
        setTamano(tamano);
        vacunaAntirrabica = vacunaAntirrabica;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null ||  tamano.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el tamaño del perro");
        }
        this.tamano = tamano.trim();
    }
    public boolean isVacunaAntirrabica() {
        return vacunaAntirrabica;
    }

    @Override
    public double calcularCostoAtencion() {
        double costo = 20000;
        if (tamano != null && tamano.equalsIgnoreCase("Grande")) {
            costo = costo +5000;
        }
        if (!isVacunaAntirrabica()){
            costo = costo + 8000;
        }
        return costo;
    }

    @Override
    public String generarResumenClinico() {
        if (isVacunaAntirrabica()) {
            return "Perro " + getNombreMascota() + " (" + tamano + "): Vacuna antirrábica al día. Control anual.";
        } else {
            return "Perro " + getNombreMascota() + " (" + tamano + "): Sin antirrábica al día. Se aplicó refuerzo; reposo 48 hrs.";
        }
    }
}
