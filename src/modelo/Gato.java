package modelo;

public class Gato extends Animal {

	private boolean esDeInterior; // true = vive en casa, false = vive fuera

	public Gato(int id, String nombre, int edad, String nombreDuenio, String telefonoDuenio, boolean esDeInterior) {
		super(id, nombre, edad, nombreDuenio, telefonoDuenio);
		this.esDeInterior = esDeInterior;
	}

	public boolean isEsDeInterior() {
		return esDeInterior;
	}

	public void setEsDeInterior(boolean esDeInterior) {
		this.esDeInterior = esDeInterior;
	}

	@Override
	public String hacerSonido() {
		return "¡Miau! 🐱";
	}

	@Override
	public String getTipoAnimal() {
		return "Gato";
	}

	@Override
	public String toString() {
		return super.toString() + ";" + (esDeInterior ? "Interior" : "Exterior");
	}

}
