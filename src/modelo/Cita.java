package modelo;

// Clase Cita, representa una cita médica en la clínica

public class Cita {

	private int idCita;
	private int idAnimal; // ID del animal que tiene la cita
	private String nombreAnimal;
	private String fecha;
	private String hora;
	private String motivo;
	private String veterinario;

	public Cita(int idCita, int idAnimal, String nombreAnimal, String fecha, String hora, String motivo,
			String veterinario) {
		this.idCita = idCita;
		this.idAnimal = idAnimal;
		this.nombreAnimal = nombreAnimal;
		this.fecha = fecha;
		this.hora = hora;
		this.motivo = motivo;
		this.veterinario = veterinario;
	}

	public int getIdCita() {
		return idCita;
	}

	public void setIdCita(int idCita) {
		this.idCita = idCita;
	}

	public int getIdAnimal() {
		return idAnimal;
	}

	public void setIdAnimal(int idAnimal) {
		this.idAnimal = idAnimal;
	}

	public String getNombreAnimal() {
		return nombreAnimal;
	}

	public void setNombreAnimal(String nombreAnimal) {
		this.nombreAnimal = nombreAnimal;
	}

	public String getFecha() {
		return fecha;
	}

	public void setFecha(String fecha) {
		this.fecha = fecha;
	}

	public String getHora() {
		return hora;
	}

	public void setHora(String hora) {
		this.hora = hora;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}

	public String getVeterinario() {
		return veterinario;
	}

	public void setVeterinario(String veterinario) {
		this.veterinario = veterinario;
	}

	@Override
	public String toString() {
		return idCita + ";" + idAnimal + ";" + nombreAnimal + ";" + fecha + ";" + hora + ";" + motivo + ";"
				+ veterinario;
	}

}
