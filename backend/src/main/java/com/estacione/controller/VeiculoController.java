package com.estacione.controller;

import com.estacione.dto.VeiculoRequestDTO;
import com.estacione.dto.VeiculoResponseDTO;
import com.estacione.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<VeiculoResponseDTO> cadastrar(@Valid @RequestBody VeiculoRequestDTO dto) {
        VeiculoResponseDTO cadastrado = veiculoService.cadastrar(dto);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(cadastrado);
    }
}
