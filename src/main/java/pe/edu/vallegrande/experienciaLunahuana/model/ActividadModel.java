package pe.edu.vallegrande.experienciaLunahuana.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonGetter;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "activity", schema = "Turismo")
@Data
public class ActividadModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_activity")
    @JsonProperty("id_activity")
    private Integer idActivity;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @NotNull(message = "La duración es obligatoria")
    @DecimalMin(value = "0.1", message = "La duración debe ser mayor a 0")
    @Column(name = "duration_hours", nullable = false)
    @JsonProperty("duration_hours")
    private Double durationHours;

    @NotNull(message = "La cuota máxima es obligatoria")
    @Min(value = 1, message = "La cuota máxima debe ser mayor a 0")
    @Column(name = "max_quota", nullable = false)
    @JsonProperty("max_quota")
    private Integer maxQuota;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio debe ser mayor o igual a 0")
    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "location", columnDefinition = "NVARCHAR(MAX)")
    private String location;

    @NotNull(message = "La dificultad es obligatoria")
    @Min(value = 1, message = "La dificultad mínima es 1")
    @Max(value = 5, message = "La dificultad máxima es 5")
    @Column(name = "difficulty", nullable = false)
    private Integer difficulty;

    // ✅ Estado booleano (true = activo, false = inactivo)
    @Column(name = "state", nullable = false, columnDefinition = "BIT DEFAULT 1")
    private Boolean state;

    // ✅ Se ejecuta automáticamente antes de insertar una nueva fila
    @PrePersist
    protected void onCreate() {
        if (state == null) {
            state = true; // Activo por defecto
        }
    }

    // ✅ Mostrar estado como 1 o 0 en JSON sin interferir con Lombok
    @JsonGetter("state")
    public int getStateValue() {
        return (state != null && state) ? 1 : 0;
    }

    @NotNull(message = "La fecha de la actividad es obligatoria")
    @Column(name = "activity_date", nullable = false)
    @JsonProperty("activity_date")
    private LocalDate activityDate;
}
