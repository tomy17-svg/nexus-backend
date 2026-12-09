package com.nexus.backend.service;

import com.nexus.backend.dto.LicenciaResponse;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.repository.LicenciaRepository;
import com.nexus.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LicenciaService {

    private final LicenciaRepository licenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public LicenciaService(LicenciaRepository licenciaRepository, UsuarioRepository usuarioRepository) {
        this.licenciaRepository = licenciaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<LicenciaResponse> misLicencias(String email) {
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
        return licenciaRepository.findByUsuarioIdOrderByFechaEmisionDesc(u.getId()).stream()
                .map(LicenciaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LicenciaResponse> listarTodas() {
        return licenciaRepository.findAllByOrderByFechaEmisionDesc().stream()
                .map(LicenciaResponse::from).toList();
    }
}
