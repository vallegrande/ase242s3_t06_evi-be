package pe.edu.vallegrande.experienciaLunahuana.service;

import pe.edu.vallegrande.experienciaLunahuana.model.ActividadModel;

import java.util.List;
import java.util.Optional;

public interface ActividadService {

    List<ActividadModel> findAll();

    Optional<ActividadModel> findById(Integer id);

    ActividadModel save(ActividadModel actividad);

    ActividadModel softDelete(Integer id);

    ActividadModel restore(Integer id);

    // 🔹 Manejo booleano: true = 1 (activo), false = 0 (inactivo)
    List<ActividadModel> findByState(Boolean state);

    // 🔹 Buscar por ID y estado
    Optional<ActividadModel> findByIdAndState(Integer idActivity, Boolean state);

    // ✅ Nuevo: cambiar estado (activar/inactivar)
    ActividadModel updateEstado(Integer id, Boolean nuevoEstado);
}
