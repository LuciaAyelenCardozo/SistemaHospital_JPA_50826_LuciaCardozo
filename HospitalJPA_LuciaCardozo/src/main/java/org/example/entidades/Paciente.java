package org.example.entidades;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(callSuper = true, exclude = {"hospital", "citas"})
@SuperBuilder
@Entity
@Table(name = "pacientes")
public class Paciente extends Persona implements Serializable {

    @Column(name = "telefono", nullable = false)
    private final String telefono;

    @Column(name = "direccion", nullable = false)
    private final String direccion;

    @OneToOne(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private final HistoriaClinica historiaClinica;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    @Setter
    private Hospital hospital;

    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Cita> citas = new ArrayList<>();

    protected Paciente(PacienteBuilder<?, ?> builder) {
        super(builder);
        this.telefono = validarString(builder.telefono, "El teléfono no puede ser nulo ni vacío");
        this.direccion = validarString(builder.direccion, "La dirección no puede ser nula ni vacía");
        this.historiaClinica = HistoriaClinica.builder()
                .paciente(this)
                .build();
    }

    public static abstract class PacienteBuilder<C extends Paciente, B extends PacienteBuilder<C, B>>
            extends PersonaBuilder<C, B> {
        private String telefono;
        private String direccion;

        public B telefono(String telefono) {
            this.telefono = telefono;
            return self();
        }

        public B direccion(String direccion) {
            this.direccion = direccion;
            return self();
        }
    }

    public void setHospital(Hospital hospital) {
        this.hospital = hospital; // solo actualiza la referencia
    }

    public void addCita(Cita cita) {
        this.citas.add(cita);
    }

    public List<Cita> getCitas() {
        return Collections.unmodifiableList(new ArrayList<>(citas));
    }

    private String validarString(String valor, String mensajeError) {
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor;
    }
}

