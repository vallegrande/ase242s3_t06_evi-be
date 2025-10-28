package pe.edu.vallegrande.experienciaLunahuana.service;

import java.util.List;
import java.util.Optional;

import pe.edu.vallegrande.experienciaLunahuana.model.CustomerModel;

public interface CustomerService {
    List<CustomerModel> findAll();
    Optional<CustomerModel> findById(Integer id);
    CustomerModel save(CustomerModel customer);
    CustomerModel update(Integer id, CustomerModel customer);
    void deleteById(Integer id);
    List<CustomerModel> findByState(Boolean state);
    CustomerModel updateState(Integer id, Boolean newState);
}