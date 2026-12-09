package com.nexus.backend.controller;
import com.nexus.backend.entity.ContactoMensaje;
import com.nexus.backend.repository.ContactoRepository;
import com.nexus.backend.service.PerfilRules;
import com.nexus.backend.exception.BusinessException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/contactos")
public class ContactoController {
 private final ContactoRepository repo;
 public ContactoController(ContactoRepository repo){this.repo=repo;}
 public record Mensaje(@NotBlank @Size(max=100) String nombre,@Size(max=100) String correo,@NotBlank @Size(max=500) String comentario){}
 @GetMapping @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
 public java.util.List<ContactoMensaje> listar(){return repo.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"fecha"));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public java.util.Map<String,Long> crear(@Valid @RequestBody Mensaje m){
  if(m.correo()!=null&&!m.correo().isBlank()&&!PerfilRules.correo(m.correo())) throw new BusinessException(HttpStatus.BAD_REQUEST,"Dominio de correo no permitido.");
  return java.util.Map.of("id",repo.save(new ContactoMensaje(m.nombre(),m.correo(),m.comentario())).getId());
 }
}
