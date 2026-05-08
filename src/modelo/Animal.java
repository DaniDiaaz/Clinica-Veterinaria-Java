package modelo;

public abstract class Animal {

	// Atributos comunes a todos los animales
	private int id;
	private String nombre;
	private int edad;
	private String nombreDuenio;
	private String telefonoDuenio;

	// Constructor de la clase base
	public Animal(int id, String nombre, int edad, String nombreDuenio, String telefonoDuenio) {
		this.id = id;
		this.nombre = nombre;
		this.edad = edad;
		this.nombreDuenio = nombreDuenio;
		this.telefonoDuenio = telefonoDuenio;
	}
	
	// Getters y setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getEdad() {
		return edad;
	}

	public void setEdad(int edad) {
		this.edad = edad;
	}

	public String getNombreDuenio() {
		return nombreDuenio;
	}

	public void setNombreDuenio(String nombreDuenio) {
		this.nombreDuenio = nombreDuenio;
	}

	public String getTelefonoDuenio() {
		return telefonoDuenio;
	}

	public void setTelefonoDuenio(String telefonoDuenio) {
		this.telefonoDuenio = telefonoDuenio;
	}

	// MÉTODO ABSTRACTO: Cada subclase implementará el método de forma diferente
	public abstract String hacerSonido();
	public abstract String getTipoAnimal();
	
	// toString
	@Override
	public String toString() {
		return id + ";" + getTipoAnimal() + ";" + nombre + ";" + edad + ";" + nombreDuenio + ";" + telefonoDuenio;
	}
	
	

}
