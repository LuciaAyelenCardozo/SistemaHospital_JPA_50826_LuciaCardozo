package org.example.entidades;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Entity
@Getter
@ToString(exclude = {"paciente", "medico", "sala"})
public class Cita implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Paciente paciente;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Medico medico;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Sala sala;

    private LocalDateTime fechaHora;

    private final BigDecimal costo;

    @Setter
    @Enumerated(EnumType.STRING)
    private EstadoCita estado;

    @Setter
    private String observaciones;

    protected Cita() { // Constructor JPA
        this.costo = BigDecimal.ZERO;
    }

    // Constructor manual con builder
    private Cita(CitaBuilder builder) {
        this.paciente = Objects.requireNonNull(builder.paciente, "El paciente no puede ser nulo");
        this.medico = Objects.requireNonNull(builder.medico, "El médico no puede ser nulo");
        this.sala = Objects.requireNonNull(builder.sala, "La sala no puede ser nula");
        this.fechaHora = Objects.requireNonNull(builder.fechaHora, "La fecha y hora no pueden ser nulas");
        this.costo = Objects.requireNonNull(builder.costo, "El costo no puede ser nulo");
        this.estado = builder.estado != null ? builder.estado : EstadoCita.PROGRAMADA;
        this.observaciones = builder.observaciones != null ? builder.observaciones : "";

        // Helper bidireccional
        if (paciente != null) paciente.addCita(this);
        if (medico != null) medico.addCita(this);
        if (sala != null) sala.addCita(this);
    }

    // ===== Builder =====
    public static CitaBuilder builder() {
        return new CitaBuilder();
    }

    public static class CitaBuilder {
        private Paciente paciente;
        private Medico medico;
        private Sala sala;
        private LocalDateTime fechaHora;
        private BigDecimal costo;
        private EstadoCita estado;
        private String observaciones;

        public CitaBuilder paciente(Paciente paciente) { this.paciente = paciente; return this; }
        public CitaBuilder medico(Medico medico) { this.medico = medico; return this; }
        public CitaBuilder sala(Sala sala) { this.sala = sala; return this; }
        public CitaBuilder fechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; return this; }
        public CitaBuilder costo(BigDecimal costo) { this.costo = costo; return this; }
        public CitaBuilder estado(EstadoCita estado) { this.estado = estado; return this; }
        public CitaBuilder observaciones(String observaciones) { this.observaciones = observaciones; return this; }

        public Cita build() { return new Cita(this); }
    }

    // ===== CSV =====
    public String toCsvString() {
        return String.format("%s,%s,%s,%s,%s,%s,%s",
                paciente.getDni(),
                medico.getDni(),
                sala.getNumero(),
                fechaHora.toString(),
                costo.toString(),
                estado.name(),
                observaciones.replaceAll(",", ";"));
    }

    public static Cita fromCsvString(String csvString,
                                     Map<String, Paciente> pacientes,
                                     Map<String, Medico> medicos,
                                     Map<String, Sala> salas) throws CitaException {
        String[] values = csvString.split(",", 7);
        if (values.length != 7) throw new CitaException("CSV inválido: " + csvString);

        Paciente paciente = pacientes.get(values[0]);
        Medico medico = medicos.get(values[1]);
        Sala sala = salas.get(values[2]);
        LocalDateTime fechaHora = LocalDateTime.parse(values[3]);
        BigDecimal costo = new BigDecimal(values[4]);
        EstadoCita estado = EstadoCita.valueOf(values[5]);
        String observaciones = values[6].replaceAll(";", ",");

        if (paciente == null || medico == null || sala == null) {
            throw new CitaException("Referencia no encontrada en CSV: " + csvString);
        }

        return Cita.builder()
                .paciente(paciente)
                .medico(medico)
                .sala(sala)
                .fechaHora(fechaHora)
                .costo(costo)
                .estado(estado)
                .observaciones(observaciones)
                .build();
    }
}
