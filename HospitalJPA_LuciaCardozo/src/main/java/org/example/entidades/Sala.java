package org.example.entidades;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = {"citas"})
@Entity
@Builder
@Table(name = "salas")
public class Sala implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true)
    private final String numero;

    @Column(name = "tipo", nullable = false)
    private final String tipo;

    @ManyToOne
    @JoinColumn(name = "departamento_id", nullable = false)
    private final Departamento departamento;

    @OneToMany(mappedBy = "sala", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Cita> citas = new ArrayList<>();

    protected Sala() { // Constructor por defecto para JPA
        this.numero = null;
        this.tipo = null;
        this.departamento = null;
    }

    private Sala(SalaBuilder builder) {
        this.numero = validarString(builder.numero, "El número de sala no puede ser nulo ni vacío");
        this.tipo = validarString(builder.tipo, "El tipo de sala no puede ser nulo ni vacío");
        this.departamento = Objects.requireNonNull(builder.departamento, "El departamento no puede ser nulo");
    }

    public static class SalaBuilder {
        private String numero;
        private String tipo;
        private Departamento departamento;

        public SalaBuilder numero(String numero) {
            this.numero = numero;
            return this;
        }

        public SalaBuilder tipo(String tipo) {
            this.tipo = tipo;
            return this;
        }

        public SalaBuilder departamento(Departamento departamento) {
            this.departamento = departamento;
            return this;
        }

        public Sala build() {
            return new Sala(this);
        }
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

