package pe.edu.vallegrande.experienciaLunahuana.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.experienciaLunahuana.model.ActividadModel;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActividadRepository extends JpaRepository<ActividadModel, Integer> {

    // 🔹 Listar todas las actividades por estado (true = activo, false = inactivo)
    List<ActividadModel> findByState(Boolean state);

    // 🔹 Buscar por ID y estado específico (true = activo, false = inactivo)
    Optional<ActividadModel> findByIdActivityAndState(Integer idActivity, Boolean state);
}
