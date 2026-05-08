package excepciones;

// Se lanza cuando el usuario introduce datos inválidos (nombre vacío, edad negativa...)

public class DatosInvalidosException extends Exception {

	public DatosInvalidosException(String mensaje) {
		super(mensaje); // Llamamos al constructor de Exception con el mensaje
	}
}
