package cl.duoc.patitassanas.model;

public abstract class Mascota implements IClinicaAtencion {
    private String codigoFicha;
    private String nombreMascota;
    private int edad;
    private double peso;
    private String estado;
    private Tutor tutor;

    public Mascota() {}

    public Mascota(String codigoFicha, String nombreMascota, int edad, double peso, String estado, Tutor tutor) {
        setCodigoFicha(codigoFicha);
        setNombreMascota(nombreMascota);
        setEdad(edad);
        setPeso(peso);
        setEstado(estado);
        setTutor(tutor);
    }

    public abstract double calcularCostoAtencion();

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public void setCodigoFicha(String codigoFicha) {
        if  (codigoFicha == null || codigoFicha.trim().toUpperCase().startsWith("VET-") || codigoFicha.trim().length() !=10){
            throw new IllegalArgumentException("El código debe tener formato VET-XXX000 (10 caracteres).");
        }
        this.codigoFicha = codigoFicha.trim().toUpperCase();
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        if  (nombreMascota == null || nombreMascota.isEmpty()){
            throw new IllegalArgumentException("El nombre de la mascota es obligatorio.");
        }
        this.nombreMascota = nombreMascota.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if  (edad < 0 ||  edad > 30){
            throw new IllegalArgumentException("El rango de edad es entre 0 y 30 años.");
        }
        this.edad = edad;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if   (peso < 0.0 || peso > 100.0){
            throw new IllegalArgumentException("El rango de peso es entre 0 y 100.0 KG");
        }
        this.peso = peso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if    (estado == null || estado.isEmpty()){
            this.estado = "En espera";
        }else{
            this.estado = estado.trim();
        }

    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {
        if    (tutor == null){
            throw new IllegalArgumentException("Mascota debe tener tutor asignado.");
        }
        this.tutor = tutor;
    }
}
