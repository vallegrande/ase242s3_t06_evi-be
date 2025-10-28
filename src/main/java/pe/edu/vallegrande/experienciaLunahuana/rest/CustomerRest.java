package pe.edu.vallegrande.experienciaLunahuana.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.vallegrande.experienciaLunahuana.model.CustomerModel;
import pe.edu.vallegrande.experienciaLunahuana.service.CustomerService;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Clientes", description = "CRUD de clientes con ID secuencial y campos en inglés")
public class CustomerRest {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "Listar todos los clientes")
    public List<CustomerModel> listar() {
        return customerService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente por ID")
    public ResponseEntity<CustomerModel> obtenerPorId(@PathVariable Integer id) {
        return customerService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/state/{state}")
    @Operation(summary = "Listar clientes por estado (true/false)")
    public List<CustomerModel> listarPorEstado(@PathVariable Boolean state) {
        return customerService.findByState(state);
    }

    @PostMapping
    @Operation(summary = "Crear nuevo cliente")
    public CustomerModel crear(@RequestBody CustomerModel customer) {
        return customerService.save(customer);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente completo")
    public ResponseEntity<CustomerModel> actualizar(@PathVariable Integer id, @RequestBody CustomerModel customer) {
        return ResponseEntity.ok(customerService.update(id, customer));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente por ID")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        customerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activar cliente")
    public ResponseEntity<CustomerModel> activar(@PathVariable Integer id) {
        return ResponseEntity.ok(customerService.updateState(id, true));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Desactivar cliente")
    public ResponseEntity<CustomerModel> desactivar(@PathVariable Integer id) {
        return ResponseEntity.ok(customerService.updateState(id, false));
    }
}