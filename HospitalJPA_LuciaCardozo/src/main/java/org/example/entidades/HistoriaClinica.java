package org.example.entidades;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = {"paciente"})
@Entity
@Builder
@Table(name = "historias_clinicas")
public class HistoriaClinica implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_historia", nullable = false, unique = true)
    private final String numeroHistoria;

    @OneToOne
    @JoinColumn(name = "paciente_id", unique = true, nullable = false)
    private final Paciente paciente;

    @Column(name = "fecha_creacion", nullable = false)
    private final LocalDateTime fechaCreacion;

    @ElementCollection
    @CollectionTable(name = "historia_diagnosticos", joinColumns = @JoinColumn(name = "historia_id"))
    @Column(name = "diagnostico")
    private final List<String> diagnosticos = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "historia_tratamientos", joinColumns = @JoinColumn(name = "historia_id"))
    @Column(name = "tratamiento")
    private final List<String> tratamientos = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "historia_alergias", joinColumns = @JoinColumn(name = "historia_id"))
    @Column(name = "alergia")
    private final List<String> alergias = new ArrayList<>();

    protected HistoriaClinica() { // Constructor por defecto para JPA
        this.numeroHistoria = null;
        this.paciente = null;
        this.fechaCreacion = null;
    }

    private HistoriaClinica(HistoriaClinicaBuilder builder) {
        this.paciente = Objects.requireNonNull(builder.paciente, "El paciente no puede ser nulo");
        this.fechaCreacion = builder.fechaCreacion != null ? builder.fechaCreacion : LocalDateTime.now();
        this.numeroHistoria = generarNumeroHistoria();
    }

    public static class HistoriaClinicaBuilder {
        private Paciente paciente;
        private LocalDateTime fechaCreacion;

        public HistoriaClinicaBuilder paciente(Paciente paciente) {
            this.paciente = paciente;
            return this;
        }

        public HistoriaClinicaBuilder fechaCreacion(LocalDateTime fechaCreacion) {
            this.fechaCreacion = fechaCreacion;
            return this;
        }

        public HistoriaClinica build() {
            return new HistoriaClinica(this);
        }
    }

    private String generarNumeroHistoria() {
        return "HC-" + paciente.getDni() + "-" + fechaCreacion.getYear();
    }

    public void agregarDiagnostico(String diagnostico) {
        if (diagnostico != null && !diagnostico.trim().isEmpty()) {
            diagnosticos.add(diagnostico);
        }
    }

    public void agregarTratamiento(String tratamiento) {
        if (tratamiento != null && !tratamiento.trim().isEmpty()) {
            tratamientos.add(tratamiento);
        }
    }

    public void agregarAlergia(String alergia) {
        if (alergia != null && !alergia.trim().isEmpty()) {
            alergias.add(alergia);
        }
    }

    public List<String> getDiagnosticos() {
        return Collections.unmodifiableList(diagnosticos);
    }

    public List<String> getTratamientos() {
        return Collections.unmodifiableList(tratamientos);
    }

    public List<String> getAlergias() {
        return Collections.unmodifiableList(alergias);
    }
}
