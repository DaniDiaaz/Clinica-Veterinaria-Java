package logica;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import datos.GestorFicheros;
import excepciones.AnimalNoEncontradoException;
import excepciones.DatosInvalidosException;
import modelo.Animal;
import modelo.Ave;
import modelo.Cita;
import modelo.Gato;
import modelo.Perro;

/*
* Esta clase es el "cerebro" del programa.
* - Gestiona la lista de animales y citas en memoria (ArrayList, HashMap).
* - Valida los datos antes de añadirlos.
* - Coordina con GestorFicheros para guardar/cargar.
* - Lanza excepciones personalizadas cuando algo falla.
*
* La UI (JavaFX) solo habla con esta clase, nunca directamente con los ficheros.
*/

public class ClinicaService {

	/*
	 * ArrayList: lista de todos los animales registrados Elegimos ArrayList porque
	 * necesitamos acceso por índice y orden de inserción
	 */

	private List<Animal> animales;

	/*
	 * HashMap: mapa de citas indexadas por ID de animal. Clave = idAnimal, Valor =
	 * lista de citas de ese animal.
	 */

	private Map<Integer, List<Cita>> citasPorAnimal;

	// Lista plana de todas las citas (para mostrar en la tabla general)

	private List<Cita> todasLasCitas;
	private int nextIdAnimal = 1; // Contador autoincremental de IDs
	private int nextIdCita = 1;

	// Constructor: carga los datos del fichero al iniciar
	public ClinicaService() {
		animales = GestorFicheros.cargarAnimales();
		todasLasCitas = GestorFicheros.cargarCitas();

		// Reconstruimos el HashMap a partir de la lista cargada
		citasPorAnimal = new HashMap<>();
		for (Cita c : todasLasCitas) {
			citasPorAnimal.computeIfAbsent(c.getIdAnimal(), k -> new ArrayList<>()).add(c);
		}

		// Calculamos el siguiente ID disponible para no repetir
		animales.stream().mapToInt(Animal::getId).max().ifPresent(max -> nextIdAnimal = max + 1);
		todasLasCitas.stream().mapToInt(Cita::getIdCita).max().ifPresent(max -> nextIdCita = max + 1);
	}

	// Añade un nuevo Perro al sistema
	public void agregarPerro(String nombre, int edad, String duenio, String telefono, String raza)
			throws DatosInvalidosException {
		validarDatosAnimal(nombre, edad, duenio, telefono);
		if (raza == null || raza.trim().isEmpty())
			throw new DatosInvalidosException("La raza no puede estar vacía");

		Perro perro = new Perro(nextIdAnimal++, nombre.trim(), edad, duenio.trim(), telefono.trim(), raza.trim());
		animales.add(perro);
		guardarTodo();

	}

	// Añade un nuevo Gato al sistema
	public void agregarGato(String nombre, int edad, String duenio, String telefono, boolean esInterior)
			throws DatosInvalidosException {
		validarDatosAnimal(nombre, edad, duenio, telefono);

		Gato gato = new Gato(nextIdAnimal++, nombre.trim(), edad, duenio.trim(), telefono.trim(), esInterior);
		animales.add(gato);
		guardarTodo();

	}

	// Añade un nuevo Ave al sistema
	public void agregarAve(String nombre, int edad, String duenio, String telefono, String especie)
			throws DatosInvalidosException {
		validarDatosAnimal(nombre, edad, duenio, telefono);
		if (especie == null || especie.trim().isEmpty())
			throw new DatosInvalidosException("La especie no puede estar vacía");

		Ave ave = new Ave(nextIdAnimal++, nombre.trim(), edad, duenio.trim(), telefono.trim(), especie.trim());
		animales.add(ave);
		guardarTodo();

	}

	/*
	 * Elimina un animal por su ID También elimina sus citas asociadas
	 */

	public void eliminarAnimal(int id) throws AnimalNoEncontradoException {
		Animal animal = buscarAnimalPorId(id); // Lanza excepción si no existe
		animales.remove(animal);

		// Eliminamos sus citas del HashMap y de la lista plana
		citasPorAnimal.remove(id);
		todasLasCitas.removeIf(c -> c.getIdAnimal() == id);
		guardarTodo();
	}

	// Buscar un animal por su ID

	public Animal buscarAnimalPorId(int id) throws AnimalNoEncontradoException {
		// Usamos stream para buscar en la lista
		return animales.stream().filter(a -> a.getId() == id).findFirst()
				.orElseThrow(() -> new AnimalNoEncontradoException("No existe ningún animal con ID: " + id));
	}

	// Filtra animales por nombre (búsqueda parcial, ignora mayúsculas)

	public List<Animal> buscarPorNombre(String texto) {
		if (texto == null || texto.trim().isEmpty())
			return new ArrayList<>(animales);
		String busqueda = texto.toLowerCase();
		return animales.stream().filter(a -> a.getNombre().toLowerCase().contains(busqueda)
				|| a.getNombreDuenio().toLowerCase().contains(busqueda)).collect(Collectors.toList());
	}

	/*
	 * Registra una cita para un animal
	 */

	public void agregarCita(int idAnimal, String fecha, String hora, String motivo, String veterinario)
			throws AnimalNoEncontradoException, DatosInvalidosException {
		Animal animal = buscarAnimalPorId(idAnimal); // Verifica que el animal existe

		if (fecha == null || fecha.trim().isEmpty())
			throw new DatosInvalidosException("La fecha es obligatoria");
		if (motivo == null || motivo.trim().isEmpty())
			throw new DatosInvalidosException("El motivo es obligatorio");
		if (veterinario == null || veterinario.trim().isEmpty())
			throw new DatosInvalidosException("El veterinario es obligatorio");

		Cita cita = new Cita(nextIdCita++, idAnimal, animal.getNombre(), fecha.trim(), hora.trim(), motivo.trim(),
				veterinario.trim());
		todasLasCitas.add(cita);

		// Añadimos el HashMap: si no existe la clave, crea una nueva lista
		citasPorAnimal.computeIfAbsent(idAnimal, k -> new ArrayList<>()).add(cita);
		guardarTodo();
	}

	// Elimina una cita por su ID

	public void eliminarCita(int idCita) {
		Cita cita = todasLasCitas.stream().filter(c -> c.getIdCita() == idCita).findFirst().orElse(null);

		if (cita != null) {
			todasLasCitas.remove(cita);
			List<Cita> citasAnimal = citasPorAnimal.get(cita.getIdAnimal());
			if (citasAnimal != null)
				citasAnimal.remove(cita);
			guardarTodo();
		}
	}

	// Getters

	public List<Animal> getTodosLosAnimales() {
		return new ArrayList<>(animales); // Devolvemos copia para proteger la lista interna
	}

	public List<Cita> getTodasLasCitas() {
		return new ArrayList<>(todasLasCitas);
	}

	public List<Cita> getCitasDeAnimal(int idAnimal) {
		return citasPorAnimal.getOrDefault(idAnimal, new ArrayList<>());
	}

	public int getTotalAnimales() {
		return animales.size();
	}

	public long getTotalPerros() {
		return animales.stream().filter(a -> a instanceof Perro).count();
	}

	public long getTotalGatos() {
		return animales.stream().filter(a -> a instanceof Gato).count();
	}

	public long getTotalAves() {
		return animales.stream().filter(a -> a instanceof Ave).count();
	}
	
	// Validación común para todos los animales
	
	private void validarDatosAnimal(String nombre, int edad, String duenio, String telefono) throws DatosInvalidosException {
		if (nombre == null || nombre.trim().isEmpty()) throw new DatosInvalidosException("El nombre del animal no puede estar vacío");
		if (edad < 0 || edad > 50) throw new DatosInvalidosException("La edad debe estar entre 0 y 50 años");
		if (duenio == null || duenio.trim().isEmpty()) throw new DatosInvalidosException("El nombre del dueño no puede estar vacío");
		if (telefono == null || telefono.trim().isEmpty()) throw new DatosInvalidosException("El teléfono no puede estar vacío");
	}
	
	// Guarda todos los datos en los ficheros correspondientes
	
	private void guardarTodo() {
		GestorFicheros.guardarAnimales(animales);
		GestorFicheros.guardarCitas(todasLasCitas);
	}
}
