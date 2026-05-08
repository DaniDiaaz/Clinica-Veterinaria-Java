package modelo;

public class Ave extends Animal {
	
	private String especie;
	
	public Ave(int id, String nombre, int edad, String nombreDuenio, String telefonoDuenio, String especie) {
		super(id, nombre, edad, nombreDuenio, telefonoDuenio);
		this.especie = especie;
	}

	public String getEspecie() {
		return especie;
	}

	public void setEspecie(String especie) {
		this.especie = especie;
	}

	@Override
	public String hacerSonido() {
		return "¡Pío pío! 🐦";
	}

	@Override
	public String getTipoAnimal() {
		return "Ave";
	}

	@Override
	public String toString() {
		return super.toString() + ";" + especie;
	}
	
	
}
