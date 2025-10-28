package pe.edu.vallegrande.experienciaLunahuana.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.experienciaLunahuana.model.ActividadModel;
import pe.edu.vallegrande.experienciaLunahuana.service.ActividadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

import jakarta.validation.Valid;
import java.util.*;

@RestController
@RequestMapping("/api/actividades")
@RequiredArgsConstructor
@Tag(name = "Actividades", description = "Endpoints para la gestión de actividades turísticas")
@CrossOrigin(origins = "*") // permite llamadas desde Angular
public class ActividadRest {

    private final ActividadService actividadService;

    // 🔹 Listar todas las actividades
    @Operation(summary = "Listar todas las actividades")
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAll() {
        List<ActividadModel> actividades = actividadService.findAll();

        List<Map<String, Object>> result = new ArrayList<>();
        for (ActividadModel act : actividades) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id_activity", act.getIdActivity());
            data.put("name", act.getName());
            data.put("activity_date", act.getActivityDate());
            data.put("price", act.getPrice());
            data.put("location", act.getLocation());
            data.put("max_quota", act.getMaxQuota());
            data.put("description", act.getDescription());
            data.put("duration_hours", act.getDurationHours());
            data.put("difficulty", act.getDifficulty());
            data.put("state", act.getState() != null && act.getState() ? 1 : 0);
            result.add(data);
        }

        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.ok(result);
    }

    // 🔹 Buscar por ID
    @Operation(summary = "Buscar actividad por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Integer id) {
        return actividadService.findById(id)
                .map(act -> {
                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("id_activity", act.getIdActivity());
                    data.put("name", act.getName());
                    data.put("activity_date", act.getActivityDate());
                    data.put("price", act.getPrice());
                    data.put("location", act.getLocation());
                    data.put("max_quota", act.getMaxQuota());
                    data.put("description", act.getDescription());
                    data.put("duration_hours", act.getDurationHours());
                    data.put("difficulty", act.getDifficulty());
                    data.put("state", act.getState() != null && act.getState() ? 1 : 0);
                    return ResponseEntity.ok(data);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // 🔹 Crear nueva actividad
    @Operation(
        summary = "Crear una nueva actividad",
        description = "Crea una nueva actividad turística. Si no se indica el estado, se asigna automáticamente a 1 (activo).",
        requestBody = @RequestBody(
            required = true,
            content = @Content(schema = @Schema(implementation = ActividadModel.class))
        )
    )
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @org.springframework.web.bind.annotation.RequestBody ActividadModel actividad) {

        // ✅ Solo asignar estado activo si no viene definido
        if (actividad.getState() == null) {
            actividad.setState(true);
        }

        ActividadModel nueva = actividadService.save(actividad);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id_activity", nueva.getIdActivity());
        data.put("name", nueva.getName());
        data.put("activity_date", nueva.getActivityDate());
        data.put("price", nueva.getPrice());
        data.put("location", nueva.getLocation());
        data.put("max_quota", nueva.getMaxQuota());
        data.put("description", nueva.getDescription());
        data.put("duration_hours", nueva.getDurationHours());
        data.put("difficulty", nueva.getDifficulty());
        data.put("state", nueva.getState() != null && nueva.getState() ? 1 : 0);

        return ResponseEntity.status(HttpStatus.CREATED).body(data);
    }

    // 🔹 Actualizar una actividad existente
    @Operation(summary = "Actualizar una actividad existente")
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Integer id,
            @Valid @org.springframework.web.bind.annotation.RequestBody ActividadModel actividad) {

        return actividadService.findById(id)
                .map(existing -> {
                    actividad.setIdActivity(id);
                    // ✅ Mantener el estado actual (no se cambia al actualizar)
                    actividad.setState(existing.getState());

                    ActividadModel updated = actividadService.save(actividad);

                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("id_activity", updated.getIdActivity());
                    data.put("name", updated.getName());
                    data.put("activity_date", updated.getActivityDate());
                    data.put("price", updated.getPrice());
                    data.put("location", updated.getLocation());
                    data.put("max_quota", updated.getMaxQuota());
                    data.put("description", updated.getDescription());
                    data.put("duration_hours", updated.getDurationHours());
                    data.put("difficulty", updated.getDifficulty());
                    data.put("state", updated.getState() != null && updated.getState() ? 1 : 0);

                    return ResponseEntity.ok(data);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // 🔹 Eliminación lógica (state = false -> 0)
    @Operation(summary = "Eliminar lógicamente una actividad (state = 0)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        try {
            ActividadModel deleted = actividadService.softDelete(id);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id_activity", deleted.getIdActivity());
            data.put("name", deleted.getName());
            data.put("activity_date", deleted.getActivityDate());
            data.put("price", deleted.getPrice());
            data.put("location", deleted.getLocation());
            data.put("max_quota", deleted.getMaxQuota());
            data.put("description", deleted.getDescription());
            data.put("duration_hours", deleted.getDurationHours());
            data.put("difficulty", deleted.getDifficulty());
            data.put("state", deleted.getState() != null && deleted.getState() ? 1 : 0);
            return ResponseEntity.ok(data);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("error", "⚠️ " + e.getMessage()));
        }
    }

    // 🔹 Restaurar actividad (state = true -> 1)
    @Operation(summary = "Restaurar una actividad eliminada (state = 1)")
    @PatchMapping("/{id}/restore")
    public ResponseEntity<Map<String, Object>> restore(@PathVariable Integer id) {
        try {
            ActividadModel restored = actividadService.restore(id);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id_activity", restored.getIdActivity());
            data.put("name", restored.getName());
            data.put("activity_date", restored.getActivityDate());
            data.put("price", restored.getPrice());
            data.put("location", restored.getLocation());
            data.put("max_quota", restored.getMaxQuota());
            data.put("description", restored.getDescription());
            data.put("duration_hours", restored.getDurationHours());
            data.put("difficulty", restored.getDifficulty());
            data.put("state", restored.getState() != null && restored.getState() ? 1 : 0);
            return ResponseEntity.ok(data);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // 🔹 Cambiar el estado de una actividad (activar/desactivar)
    @Operation(summary = "Cambiar estado de una actividad (1 = activo, 0 = inactivo)")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Map<String, Object>> changeState(
            @PathVariable Integer id,
            @org.springframework.web.bind.annotation.RequestBody Map<String, Object> body) {

        try {
            Integer stateInt = (Integer) body.get("state");
            Boolean nuevoEstado = stateInt != null && stateInt == 1;

            ActividadModel updated = actividadService.updateEstado(id, nuevoEstado);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id_activity", updated.getIdActivity());
            data.put("name", updated.getName());
            data.put("activity_date", updated.getActivityDate());
            data.put("price", updated.getPrice());
            data.put("location", updated.getLocation());
            data.put("max_quota", updated.getMaxQuota());
            data.put("description", updated.getDescription());
            data.put("duration_hours", updated.getDurationHours());
            data.put("difficulty", updated.getDifficulty());
            data.put("state", updated.getState() != null && updated.getState() ? 1 : 0);

            return ResponseEntity.ok(data);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("error", "⚠️ " + e.getMessage()));
        }
    }

    // 🔹 Listar actividades filtradas por estado (1 = activo, 0 = inactivo)
    @Operation(summary = "Listar actividades filtradas por estado (1 = activo, 0 = inactivo)")
    @GetMapping("/state/{state}")
    public ResponseEntity<List<Map<String, Object>>> getByState(@PathVariable String state) {
        Boolean stateValue;

        if (state.equalsIgnoreCase("A") || state.equals("1") || state.equalsIgnoreCase("true")) {
            stateValue = true;
        } else if (state.equalsIgnoreCase("I") || state.equals("0") || state.equalsIgnoreCase("false")) {
            stateValue = false;
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        List<ActividadModel> actividades = actividadService.findByState(stateValue);
        List<Map<String, Object>> result = new ArrayList<>();

        for (ActividadModel act : actividades) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id_activity", act.getIdActivity());
            data.put("name", act.getName());
            data.put("activity_date", act.getActivityDate());
            data.put("price", act.getPrice());
            data.put("location", act.getLocation());
            data.put("max_quota", act.getMaxQuota());
            data.put("description", act.getDescription());
            data.put("duration_hours", act.getDurationHours());
            data.put("difficulty", act.getDifficulty());
            data.put("state", act.getState() != null && act.getState() ? 1 : 0);
            result.add(data);
        }

        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        return ResponseEntity.ok(result);
    }
}
