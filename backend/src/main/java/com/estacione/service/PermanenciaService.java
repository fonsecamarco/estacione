package com.estacione.service;

import com.estacione.dto.PermanenciaRequestDTO;
import com.estacione.dto.PermanenciaResponseDTO;
import com.estacione.exception.PermanenciaJaAbertaException;
import com.estacione.exception.VeiculoNaoEncontradoException;
import com.estacione.model.Permanencia;
import com.estacione.model.Veiculo;
import com.estacione.repository.PermanenciaRepository;
import com.estacione.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PermanenciaService {

    private final PermanenciaRepository permanenciaRepository;
    private final VeiculoRepository veiculoRepository;

    public PermanenciaService(PermanenciaRepository permanenciaRepository, VeiculoRepository veiculoRepository) {
        this.permanenciaRepository = permanenciaRepository;
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional
    public PermanenciaResponseDTO checkin(PermanenciaRequestDTO dto) {

        Veiculo veiculo = veiculoRepository.findById(dto.getVeiculoId())
                .orElseThrow(() -> new VeiculoNaoEncontradoException("Veiculo não encontrado"));

        if (permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(dto.getVeiculoId())) {
            throw new PermanenciaJaAbertaException("Veiculo ja possui permanencia aberta");
        }

        Permanencia permanencia = new Permanencia();
        permanencia.setVeiculo(veiculo);
        permanencia.setEntrada(LocalDateTime.now());
        Permanencia salvo = permanenciaRepository.save(permanencia);

        return new PermanenciaResponseDTO(
                salvo.getId(),
                salvo.getVeiculo().getId(),
                salvo.getEntrada(),
                salvo.getSaida(),
                salvo.getValor());
    }
}
