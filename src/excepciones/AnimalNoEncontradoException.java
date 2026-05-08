package excepciones;

/*
 * EXCEPCIÓN PERSONALIZADA Extendemos Exception (excepción comprobada) para
 * crear nuestro propio tipo de error. Se lanza cuando se intenta
 * buscar/eliminar un animal que no existe en el sistema.
 */

public class AnimalNoEncontradoException extends Exception {
	
	// Constructor que recibe un mensaje descriptivo del error
	public AnimalNoEncontradoException(String mensaje) {
		super(mensaje); // Llamamos al constructor de Exception con el mensaje
	}
}
