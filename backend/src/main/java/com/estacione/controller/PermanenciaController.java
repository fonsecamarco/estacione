package com.estacione.controller;

import com.estacione.dto.PermanenciaRequestDTO;
import com.estacione.dto.PermanenciaResponseDTO;
import com.estacione.service.PermanenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/permanencias")
public class PermanenciaController {

    private final PermanenciaService permanenciaService;

    public PermanenciaController(PermanenciaService permanenciaService) {
        this.permanenciaService = permanenciaService;
    }

    @PostMapping
    public ResponseEntity<PermanenciaResponseDTO> checkin(@Valid @RequestBody PermanenciaRequestDTO dto) {

        PermanenciaResponseDTO cadastrado = permanenciaService.checkin(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(cadastrado);
    }

    @PostMapping("/{id}/checkout")
    public ResponseEntity<PermanenciaResponseDTO> checkout(@PathVariable Long id) {

        PermanenciaResponseDTO finalizada = permanenciaService.checkout(id);

        return ResponseEntity.ok(finalizada);
    }
}
