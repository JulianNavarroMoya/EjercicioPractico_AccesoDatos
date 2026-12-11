package org.example.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Mascota de la clínica. Lado contenedor de la relación con Visita.
 */
@Entity
@Table(name = "mascota")
@Getter
@Setter
@NoArgsConstructor
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 30)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", nullable = false, length = 80)
    private String nombreDueno;

    @Column(name = "telefono_dueno", length = 20)
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    private List<Visita> visitas = new ArrayList<>();

    /**
     * Añade una visita manteniendo los dos lados de la relación.
     */
    public void addVisita(Visita visita) {
        visitas.add(visita);
        visita.setMascota(this);
    }

    // toString a mano para no recorrer las visitas (evita recursión).
    @Override
    public String toString() {
        return "Mascota{id=" + id + ", nombre='" + nombre + "', especie='" + especie
                + "', fechaNacimiento=" + fechaNacimiento + ", nombreDueno='" + nombreDueno
                + "', telefonoDueno='" + telefonoDueno + "', ultimaVisita=" + ultimaVisita + "}";
    }
}
