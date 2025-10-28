package pe.edu.vallegrande.experienciaLunahuana.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.vallegrande.experienciaLunahuana.model.CustomerModel;

public interface CustomerRepository extends JpaRepository<CustomerModel, Integer> {

    // Buscar por email (ignorando mayúsculas)
    List<CustomerModel> findByEmailContainingIgnoreCase(String email);

    // Buscar por estado (activo/inactivo)
    List<CustomerModel> findByState(Boolean state);

    // Validaciones útiles
    boolean existsByDocNumber(String docNumber);
    boolean existsByEmail(String email);
}