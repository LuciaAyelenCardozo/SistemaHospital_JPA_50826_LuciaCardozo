package org.example;

import jakarta.persistence.*;
import org.example.entidades.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        System.out.println("================================================================================");
        System.out.println("SISTEMA DE GESTIÓN HOSPITALARIA - JPA");
        System.out.println("================================================================================\n");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hospital-persistence-unit");
        EntityManager em = emf.createEntityManager();

        try {
            // 1. CREANDO ESTRUCTURA HOSPITALARIA
            System.out.println(">>> 1. CREANDO ESTRUCTURA HOSPITALARIA...");

            em.getTransaction().begin();
            Hospital hospital = inicializarHospitalConDatos();
            em.persist(hospital);
            em.getTransaction().commit();

            System.out.println("✔ Hospital creado: " + hospital.getNombre());
            System.out.println("✔ Departamentos creados: " + hospital.getDepartamentos().size());
            System.out.println("✔ Salas totales creadas: " +
                    hospital.getDepartamentos().stream().mapToInt(d -> d.getSalas().size()).sum() + "\n");


            // 2. REGISTRANDO MÉDICOS
            System.out.println(">>> 2. REGISTRANDO MÉDICOS...");
            for (Departamento d : hospital.getDepartamentos()) {
                for (Medico m : d.getMedicos()) {
                    System.out.println("✔ Dr. " + m.getNombre() + " " + m.getApellido() + " - " + d.getNombre());
                }
            }
            System.out.println();

            // 3. REGISTRANDO PACIENTES
            System.out.println(">>> 3. REGISTRANDO PACIENTES...");
            for (Paciente p : hospital.getPacientes()) {
                System.out.println("✔ " + p.getNombre() + " " + p.getApellido() +
                        " - HC: " + p.getHistoriaClinica().getNumeroHistoria());
            }
            System.out.println();

            // 4. PROGRAMANDO CITAS
            System.out.println(">>> 4. PROGRAMANDO CITAS MÉDICAS...");

            em.getTransaction().begin();

            Medico cardiologo = obtenerMedicoPorEspecialidad(em, EspecialidadMedica.CARDIOLOGIA);
            Medico pediatra = obtenerMedicoPorEspecialidad(em, EspecialidadMedica.PEDIATRIA);
            Medico trauma = obtenerMedicoPorEspecialidad(em, EspecialidadMedica.TRAUMATOLOGIA);

            Paciente p1 = obtenerPacientePorNombre(em, "María");
            Paciente p2 = obtenerPacientePorNombre(em, "Juan");
            Paciente p3 = obtenerPacientePorNombre(em, "Sofía");

            Sala sCardio = obtenerSalaPorEspecialidad(em, EspecialidadMedica.CARDIOLOGIA);
            Sala sPedia = obtenerSalaPorEspecialidad(em, EspecialidadMedica.PEDIATRIA);
            Sala sTrauma = obtenerSalaPorEspecialidad(em, EspecialidadMedica.TRAUMATOLOGIA);

            LocalDateTime base = LocalDateTime.now().plusDays(1);

            Cita c1 = Cita.builder()
                    .paciente(p1).medico(cardiologo).sala(sCardio)
                    .fechaHora(base.withHour(10))
                    .costo(new BigDecimal("150000"))
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Chequeo cardiológico anual")
                    .build();

            Cita c2 = Cita.builder()
                    .paciente(p2).medico(trauma).sala(sTrauma)
                    .fechaHora(base.plusDays(1).withHour(14))
                    .costo(new BigDecimal("120000"))
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Revisión post-fractura")
                    .build();

            Cita c3 = Cita.builder()
                    .paciente(p3).medico(pediatra).sala(sPedia)
                    .fechaHora(base.plusDays(2).withHour(9))
                    .costo(new BigDecimal("90000"))
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Control pediátrico")
                    .build();

            em.persist(c1);
            em.persist(c2);
            em.persist(c3);

            em.getTransaction().commit();

            System.out.println("✔ Cita #1 - " + c1.getFechaHora().toLocalDate() + " " + c1.getFechaHora().toLocalTime()
                    + " con Dr. " + cardiologo.getApellido() + " en " + sCardio.getNumero()
                    + " - Estado: " + c1.getEstado());
            System.out.println("✔ Cita #2 - " + c2.getFechaHora().toLocalDate() + " " + c2.getFechaHora().toLocalTime()
                    + " con Dr. " + trauma.getApellido() + " en " + sTrauma.getNumero()
                    + " - Estado: " + c2.getEstado());
            System.out.println("✔ Cita #3 - " + c3.getFechaHora().toLocalDate() + " " + c3.getFechaHora().toLocalTime()
                    + " con Dr. " + pediatra.getApellido() + " en " + sPedia.getNumero()
                    + " - Estado: " + c3.getEstado() + "\n");


            // 5. CONSULTAS JPQL
            System.out.println(">>> 5. EJECUTANDO CONSULTAS JPQL...\n");

            //Mostrar Médicos registrados
            List<Medico> medicos = em.createQuery("SELECT m FROM Medico m", Medico.class).getResultList();
            System.out.println("--- Total de Médicos: " + medicos.size() + " ---");
            medicos.forEach(m ->
                    System.out.println("  • " + m.getNombre() + " " + m.getApellido() +
                            " - " + m.getEspecialidad() + " (Mat: " + m.getMatricula().getNumero() + ")"));
            System.out.println();

            // Contar cantidad de Médicos de determinada especialidad
            TypedQuery<Medico> queryCardiologos = em.createQuery(
                    "SELECT m FROM Medico m WHERE m.especialidad = :esp", Medico.class
            );
            queryCardiologos.setParameter("esp", EspecialidadMedica.CARDIOLOGIA);
            List<Medico> cardiologos = queryCardiologos.getResultList();
            System.out.println("\n--- Cardiólogos: " + cardiologos.size() + " ---");
            for (Medico m : cardiologos) {
                System.out.println("  • " + m.getNombreCompleto());
            }

            //Mostrar Pacientes registrados
            List<Paciente> pacientes = em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
            System.out.println("\n--- Pacientes registrados: " + pacientes.size() + " ---");
            pacientes.forEach(p ->
                    System.out.println("  • " + p.getNombre() + " " + p.getApellido()));
            System.out.println();

            // Contar citas por estado
            System.out.println("\n--- Estadísticas de Citas por Estado ---");
            for (EstadoCita estado : EstadoCita.values()) {
                TypedQuery<Long> queryCount = em.createQuery(
                        "SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado", Long.class
                );
                queryCount.setParameter("estado", estado);
                Long count = queryCount.getSingleResult();
                if (count > 0) {
                    System.out.println("  • " + estado + ": " + count + "\n");
                }
            }

            //Mostrar citas programadas en orden
            System.out.println("\n--- Citas Programadas en orden ---");
            TypedQuery<Cita> query = em.createQuery(
                    "SELECT c FROM Cita c ORDER BY c.fechaHora", Cita.class);
            List<Cita> citas = query.getResultList();
            for (Cita c : citas) {
                System.out.println("Paciente: " + c.getPaciente().getNombre() +
                        ", Médico: " + c.getMedico().getNombre() +
                        ", Sala: " + c.getSala().getDepartamento() +
                        ", Fecha y Hora: " + c.getFechaHora() + "\n");
            }


            // 6. ESTADÍSTICAS GENERALES
            System.out.println("\n>>> 6. ESTADÍSTICAS GENERALES DEL SISTEMA...");
            System.out.println("  • Hospitales registrados: " + em.createQuery("SELECT COUNT(h) FROM Hospital h", Long.class).getSingleResult());
            System.out.println("  • Departamentos: " + hospital.getDepartamentos().size());
            System.out.println("  • Salas disponibles: " + em.createQuery("SELECT COUNT(s) FROM Sala s", Long.class).getSingleResult());
            System.out.println("  • Médicos activos: " + medicos.size());
            System.out.println("  • Pacientes registrados: " + pacientes.size());
            System.out.println("  • Citas programadas: " + em.createQuery("SELECT COUNT(c) FROM Cita c", Long.class).getSingleResult() + "\n");

            // 7. ACTUALIZANDO ESTADO DE CITA
            System.out.println(">>> 7. ACTUALIZANDO ESTADO DE CITA...");

            em.getTransaction().begin();
            c2.setEstado(EstadoCita.COMPLETADA);
            em.merge(c2);
            em.getTransaction().commit();

            System.out.println("\n✔ Cita actualizada:");
            System.out.println("Paciente: " + c2.getPaciente().getNombre());
            System.out.println("Médico: " + c2.getMedico().getNombre());
            System.out.println("Fecha y Hora: " + c2.getFechaHora());
            System.out.println("Nuevo Estado: " + c2.getEstado() + "\n");


            System.out.println("================================================================================");
            System.out.println("SISTEMA EJECUTADO EXITOSAMENTE");
            System.out.println("================================================================================\n");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error: " + e.getMessage());
        } finally {
            em.close();
            emf.close();
        }
    }

    // ==============================================================
    // MÉTODOS AUXILIARES

    private static Hospital inicializarHospitalConDatos() {
        Hospital hospital = Hospital.builder()
                .nombre("Hospital Central de Buenos Aires")
                .direccion("Av. Libertador 1234")
                .telefono("011-4567-8901")
                .build();

        Departamento cardio = Departamento.builder()
                .nombre("Cardiología")
                .especialidad(EspecialidadMedica.CARDIOLOGIA)
                .build();

        Departamento pedia = Departamento.builder()
                .nombre("Pediatría")
                .especialidad(EspecialidadMedica.PEDIATRIA)
                .build();

        Departamento trauma = Departamento.builder()
                .nombre("Traumatología")
                .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                .build();

        hospital.agregarDepartamento(cardio);
        hospital.agregarDepartamento(pedia);
        hospital.agregarDepartamento(trauma);

        cardio.crearSala("CARD-101", "Consultorio");
        pedia.crearSala("PED-101", "Consultorio");
        trauma.crearSala("TRAUMA-101", "Emergencias");

        Medico m1 = Medico.builder().nombre("Carlos").apellido("González")
                .dni("12345678").especialidad(EspecialidadMedica.CARDIOLOGIA)
                .numeroMatricula("MP-12345").fechaNacimiento(LocalDate.of(1975, 5, 15))
                .tipoSangre(TipoSangre.A_POSITIVO).build();

        Medico m2 = Medico.builder().nombre("Ana").apellido("Martínez")
                .dni("23456789").especialidad(EspecialidadMedica.PEDIATRIA)
                .numeroMatricula("MP-23456").fechaNacimiento(LocalDate.of(1980, 8, 22))
                .tipoSangre(TipoSangre.O_NEGATIVO).build();

        Medico m3 = Medico.builder().nombre("Roberto").apellido("Fernández")
                .dni("34567890").especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                .numeroMatricula("MP-34567").fechaNacimiento(LocalDate.of(1978, 3, 10))
                .tipoSangre(TipoSangre.B_POSITIVO).build();

        cardio.agregarMedico(m1);
        pedia.agregarMedico(m2);
        trauma.agregarMedico(m3);

        Paciente p1 = Paciente.builder().nombre("María").apellido("López")
                .dni("11111111").tipoSangre(TipoSangre.A_POSITIVO)
                .direccion("Calle Falsa 123").telefono("011-1111-1111")
                .fechaNacimiento(LocalDate.of(1985, 12, 5)).build();

        Paciente p2 = Paciente.builder().nombre("Juan").apellido("Pérez")
                .dni("22222222").tipoSangre(TipoSangre.O_POSITIVO)
                .direccion("Av. Siempreviva 456").telefono("011-2222-2222")
                .fechaNacimiento(LocalDate.of(2010, 6, 15)).build();

        Paciente p3 = Paciente.builder().nombre("Sofía").apellido("Rodríguez")
                .dni("33333333").tipoSangre(TipoSangre.AB_NEGATIVO)
                .direccion("Belgrano 789").telefono("011-3333-3333")
                .fechaNacimiento(LocalDate.of(1992, 9, 28)).build();

        hospital.agregarPaciente(p1);
        hospital.agregarPaciente(p2);
        hospital.agregarPaciente(p3);

        p1.getHistoriaClinica().agregarDiagnostico("Hipertensión");
        p2.getHistoriaClinica().agregarDiagnostico("Alergia a Ibuprofeno");
        p3.getHistoriaClinica().agregarDiagnostico("Fractura de muñeca");

        return hospital;
    }

    private static Medico obtenerMedicoPorEspecialidad(EntityManager em, EspecialidadMedica esp) {
        return em.createQuery("SELECT m FROM Medico m WHERE m.especialidad = :esp", Medico.class)
                .setParameter("esp", esp).setMaxResults(1).getSingleResult();
    }

    private static Paciente obtenerPacientePorNombre(EntityManager em, String nombre) {
        return em.createQuery("SELECT p FROM Paciente p WHERE p.nombre = :nombre", Paciente.class)
                .setParameter("nombre", nombre).setMaxResults(1).getSingleResult();
    }

    private static Sala obtenerSalaPorEspecialidad(EntityManager em, EspecialidadMedica esp) {
        return em.createQuery("SELECT s FROM Sala s WHERE s.departamento.especialidad = :esp", Sala.class)
                .setParameter("esp", esp).setMaxResults(1).getSingleResult();
    }
}

