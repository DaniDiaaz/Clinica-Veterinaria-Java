package modelo;

public class Perro extends Animal {
	
	// Atributos propios de la clase
	private String raza;
	
	// Constructor
	public Perro(int id, String nombre, int edad, String nombreDuenio, String telefonoDuenio, String raza) {
		super(id, nombre, edad, nombreDuenio, telefonoDuenio); // Constructor del padre
		this.raza = raza;
	}

	public String getRaza() {
		return raza;
	}

	public void setRaza(String raza) {
		this.raza = raza;
	}
	
	// Importamos los métodos de la clase abstracta para hacer su propia implementación
	@Override
	public String hacerSonido() {
		return "¡Guau! 🐶";
	}

	@Override
	public String getTipoAnimal() {
		return "Perro";
	}
	
	// Sobreescribimos toString() para añadir la raza al fichero
	@Override
	public String toString() {
		return super.toString() + ";" + raza;
	}
	
	
	
}
