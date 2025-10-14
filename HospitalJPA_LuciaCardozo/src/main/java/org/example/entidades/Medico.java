package org.example.entidades;

import jakarta.persistence.*;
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
@ToString(callSuper = true, exclude = {"departamento", "citas"})
@SuperBuilder
@Entity
@Table(name = "medicos")
public class Medico extends Persona implements Serializable {

    @Embedded
    private final Matricula matricula;

    @Enumerated(EnumType.STRING)
    @Column(name = "especialidad", nullable = false)
    private final EspecialidadMedica especialidad;

    @ManyToOne
    @JoinColumn(name = "departamento_id")
    @Setter
    private Departamento departamento;

    @OneToMany(mappedBy = "medico", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Cita> citas;

    protected Medico(MedicoBuilder<?, ?> builder) {
        super(builder);
        this.matricula = new Matricula(builder.numeroMatricula);
        this.especialidad = Objects.requireNonNull(builder.especialidad, "La especialidad no puede ser nula");
        this.citas = new ArrayList<>(); // Obligatorio
    }

    public static abstract class MedicoBuilder<C extends Medico, B extends MedicoBuilder<C, B>>
            extends PersonaBuilder<C, B> {
        private String numeroMatricula;
        private EspecialidadMedica especialidad;

        public B numeroMatricula(String numeroMatricula) {
            this.numeroMatricula = numeroMatricula;
            return self();
        }

        public B especialidad(EspecialidadMedica especialidad) {
            this.especialidad = especialidad;
            return self();
        }
    }

    public void setDepartamento(Departamento departamento) {
        if (this.departamento != departamento) {
            this.departamento = departamento;
        }
    }

    public void addCita(Cita cita) {
        this.citas.add(cita);
    }

    public List<Cita> getCitas() {
        return Collections.unmodifiableList(new ArrayList<>(citas));
    }
}
