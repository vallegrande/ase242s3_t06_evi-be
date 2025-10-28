package pe.edu.vallegrande.experienciaLunahuana.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.vallegrande.experienciaLunahuana.model.CustomerModel;
import pe.edu.vallegrande.experienciaLunahuana.repository.CustomerRepository;
import pe.edu.vallegrande.experienciaLunahuana.service.CustomerService;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public List<CustomerModel> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public Optional<CustomerModel> findById(Integer id) {
        return customerRepository.findById(id);
    }

    @Override
    public CustomerModel save(CustomerModel customer) {
        customer.setState(true); // Activo por defecto
        return customerRepository.save(customer);
    }

    @Override
    public CustomerModel update(Integer id, CustomerModel customer) {
        return customerRepository.findById(id).map(c -> {
            c.setName(customer.getName());
            c.setLastName(customer.getLastName());
            c.setBirthDate(customer.getBirthDate());
            c.setDocType(customer.getDocType());
            c.setDocNumber(customer.getDocNumber());
            c.setEmail(customer.getEmail());
            c.setPhoneNumber(customer.getPhoneNumber());
            c.setState(customer.getState());
            return customerRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    @Override
    public void deleteById(Integer id) {
        customerRepository.findById(id).ifPresent(c -> {
            c.setState(false); // Desactivar lógicamente
            customerRepository.save(c);
        });
    }

    @Override
    public List<CustomerModel> findByState(Boolean state) {
        return customerRepository.findByState(state);
    }

    @Override
    public CustomerModel updateState(Integer id, Boolean newState) {
        return customerRepository.findById(id)
            .map(c -> {
                c.setState(newState);
                return customerRepository.save(c);
            })
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }
}