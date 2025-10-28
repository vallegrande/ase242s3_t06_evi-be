package pe.edu.vallegrande.experienciaLunahuana.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.vallegrande.experienciaLunahuana.model.ActividadModel;
import pe.edu.vallegrande.experienciaLunahuana.repository.ActividadRepository;
import pe.edu.vallegrande.experienciaLunahuana.service.ActividadService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ActividadServiceImpl implements ActividadService {

    private final ActividadRepository actividadRepository;

    @Override
    public List<ActividadModel> findAll() {
        return actividadRepository.findAll();
    }

    @Override
    public Optional<ActividadModel> findById(Integer id) {
        return actividadRepository.findById(id);
    }

    @Override
    public ActividadModel save(ActividadModel actividad) {
        // ✅ Asegurar que siempre tenga un estado válido
        if (actividad.getState() == null) {
            actividad.setState(true); // Por defecto, se crea como activa
        }
        return actividadRepository.save(actividad);
    }

    @Override
    public ActividadModel softDelete(Integer id) {
        ActividadModel actividad = actividadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Actividad no encontrada con id " + id));
        actividad.setState(false); // ✅ false = inactiva
        return actividadRepository.save(actividad);
    }

    @Override
    public ActividadModel restore(Integer id) {
        ActividadModel actividad = actividadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Actividad no encontrada con id " + id));
        actividad.setState(true); // ✅ true = activa
        return actividadRepository.save(actividad);
    }

    @Override
    public List<ActividadModel> findByState(Boolean state) { // ✅ cambiado a Boolean
        return actividadRepository.findByState(state);
    }

    // ✅ Buscar por ID y estado (Boolean)
    @Override
    public Optional<ActividadModel> findByIdAndState(Integer idActivity, Boolean state) {
        return actividadRepository.findByIdActivityAndState(idActivity, state);
    }

    // ✅ Nuevo método: actualizar estado (activar/inactivar)
    @Override
    public ActividadModel updateEstado(Integer id, Boolean nuevoEstado) {
        ActividadModel actividad = actividadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Actividad no encontrada con id " + id));
        actividad.setState(nuevoEstado);
        return actividadRepository.save(actividad);
    }
}
