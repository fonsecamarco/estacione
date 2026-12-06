package com.estacione.service;

import com.estacione.dto.PermanenciaRequestDTO;
import com.estacione.dto.PermanenciaResponseDTO;
import com.estacione.exception.PermanenciaJaAbertaException;
import com.estacione.exception.PermanenciaJaFinalizadaException;
import com.estacione.exception.PermanenciaNaoEncontradaException;
import com.estacione.exception.VeiculoNaoEncontradoException;
import com.estacione.model.Permanencia;
import com.estacione.model.Veiculo;
import com.estacione.repository.PermanenciaRepository;
import com.estacione.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class PermanenciaService {

    private final PermanenciaRepository permanenciaRepository;
    private final VeiculoRepository veiculoRepository;

    private static final BigDecimal TARIFA_POR_HORA = new BigDecimal("10.00");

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

    @Transactional
    public PermanenciaResponseDTO checkout(Long id) {

        Permanencia permanencia = permanenciaRepository.findById(id)
                .orElseThrow(() -> new PermanenciaNaoEncontradaException("Permanencia nao encontrada"));

        if (permanencia.getSaida() != null) {
            throw new PermanenciaJaFinalizadaException("Permanencia ja finalizada");
        }

        permanencia.setSaida(LocalDateTime.now());
        permanencia.setValor(calcularValor(permanencia.getEntrada(), permanencia.getSaida()));
        Permanencia salvo = permanenciaRepository.save(permanencia);

        return new PermanenciaResponseDTO(
                salvo.getId(),
                salvo.getVeiculo().getId(),
                salvo.getEntrada(),
                salvo.getSaida(),
                salvo.getValor());
    }

    private BigDecimal calcularValor(LocalDateTime entrada, LocalDateTime saida) {
        long minutos = Duration.between(entrada, saida).toMinutes();
        long horas = Math.max(1, (minutos + 59) / 60);
        return TARIFA_POR_HORA.multiply(BigDecimal.valueOf(horas));
    }
}
