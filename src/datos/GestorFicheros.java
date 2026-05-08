package datos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import modelo.Animal;
import modelo.Ave;
import modelo.Gato;
import modelo.Perro;

/*
 * Esta clase se encarga de LEER y ESCRIBIR los datos en ficheros.txt.
 * Así los datos se guardan aunque cerremos el programa.
 * 
 * Usamos BufferedReader / Writer para mayor eficiencia.
 */
public class GestorFicheros {

	// Rutas de los ficheros (se crean en la misma carpeta donde se ejecuta el
	// programa)
	private static final String FICHERO_ANIMALES = "animales.txt";
	private static final String FICHERO_CITAS = "citas.txt";

	// Guarda todos los animales en el fichero (sobreescribe al contenido anterior)
	// Usamos try-with-resources: el fichero se cierra automáticamente

	public static void guardarAnimales(List<Animal> animales) {
		// try-with-resources: equivale a abrir el fichero y cerrarlo en el finally
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(FICHERO_ANIMALES));
			for (Animal a : animales) {
				bw.write(a.toString()); // Cada animal ocupa una linea
				bw.newLine();
			}
		} catch (IOException e) {
			System.err.println("Error al guardar animales: " + e.getMessage());
		}
	}

	/*
	 * Lee todos los animales del fichero y lo devuelve como ArrayList Cada línea
	 * tiene el formato: id;tipo;nombre;edad;duenio;telefono;datoExtra
	 */

	public static List<Animal> cargarAnimales() {
		List<Animal> animales = new ArrayList<>();
		File fichero = new File(FICHERO_ANIMALES);

		// Si el fichero no existe todavía, devolvemos la lista vacía
		if (!fichero.exists())
			return animales;

		try {
			BufferedReader br = new BufferedReader(new FileReader(FICHERO_ANIMALES));
			String linea;
			// Leemos línea a línea hasta que no haya más (readLine devuelve null al final)
			while ((linea = br.readLine()) != null) {
				if (!linea.trim().isEmpty()) {
					Animal a = parsearAnimal(linea); // Convertimos el texto en objeto
					if (a != null)
						animales.add(a);
				}
			}
		} catch (IOException e) {
			System.err.println("Error al cargar animales: " + e.getMessage());
		}

		return animales;
	}

	/*
	 * PARSEO: Convierte una línea de texto en un objeto Animal del tipo correcto.
	 * Ejemplo: "1;Perro;Rex;3;Juan;600123456;Labrador"
	 */

	private static Animal parsearAnimal(String linea) {
		String[] partes = linea.split(";"); // Dividimos por ";"
		try {
			int id = Integer.parseInt(partes[0]);
			String tipo = partes[1];
			String nombre = partes[2];
			int edad = Integer.parseInt(partes[3]);
			String duenio = partes[4];
			String telefono = partes[5];
			String datoExtra = partes.length > 6 ? partes[6] : "";

			// Según el tipo creamos la clase correcta (Polimorfismo en acción)
			switch (tipo) {
			case "Perro":
				return new Perro(id, nombre, edad, duenio, telefono, datoExtra);
			case "Gato":
				boolean esInterior = datoExtra.equals("Interior");
				return new Gato(id, nombre, edad, duenio, telefono, esInterior);
			case "Ave":
				return new Ave(id, nombre, edad, duenio, telefono, datoExtra);
			default:
				return null;
			}
		} catch (Exception e) {
			System.err.println("Error al parsear línea: " + linea);
			return null;
		}
	}

	// Guarda todas las citas en el fichero
	public static void guardarCitas(List<modelo.Cita> citas) {
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(FICHERO_CITAS));
			for (modelo.Cita c : citas) {
				bw.write(c.toString());
				bw.newLine();
			}
		} catch (IOException e) {
			System.err.println("Error al guardar citas: " + e.getMessage());

		}
	}

	// Carga todas las citas del fichero
	public static List<modelo.Cita> cargarCitas() {
		List<modelo.Cita> citas = new ArrayList<>();
		File fichero = new File(FICHERO_CITAS);

		if (!fichero.exists())
			return citas;

		try {
			BufferedReader br = new BufferedReader(new FileReader(FICHERO_CITAS));
			String linea;
			while ((linea = br.readLine()) != null) {
				if (!linea.trim().isEmpty()) {
					String[] p = linea.split(";");
					if (p.length >= 7) {
						modelo.Cita c = new modelo.Cita(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p[2], p[3],
								p[4], p[5], p[6]);
						citas.add(c);
					}
				}
			}
		} catch (IOException e) {
			System.err.println("Error al cargar citas: " + e.getMessage());
		}

		return citas;
	}
}
