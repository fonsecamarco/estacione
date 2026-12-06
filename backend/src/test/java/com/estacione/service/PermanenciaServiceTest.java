package com.estacione.service;

import com.estacione.dto.PermanenciaRequestDTO;
import com.estacione.dto.PermanenciaResponseDTO;
import com.estacione.exception.PermanenciaJaAbertaException;
import com.estacione.exception.PermanenciaJaFinalizadaException;
import com.estacione.exception.PermanenciaNaoEncontradaException;
import com.estacione.exception.VeiculoNaoEncontradoException;
import com.estacione.model.Cliente;
import com.estacione.model.Permanencia;
import com.estacione.model.Veiculo;
import com.estacione.repository.PermanenciaRepository;
import com.estacione.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PermanenciaServiceTest {

    @Mock
    private PermanenciaRepository permanenciaRepository;

    @Mock
    private VeiculoRepository veiculoRepository;

    @InjectMocks
    private PermanenciaService permanenciaService;

    private Veiculo veiculo(Long id) {
        Cliente cliente = new Cliente();
        cliente.setId(1L);

        Veiculo veiculo = new Veiculo();
        veiculo.setId(id);
        veiculo.setPlaca("ABC1D23");
        veiculo.setCliente(cliente);
        return veiculo;
    }

    private PermanenciaRequestDTO requestDTO(Long veiculoId) {
        PermanenciaRequestDTO dto = new PermanenciaRequestDTO();
        dto.setVeiculoId(veiculoId);
        return dto;
    }

    private Permanencia permanencia(Long id, Veiculo veiculo, LocalDateTime entrada, LocalDateTime saida) {
        Permanencia permanencia = new Permanencia();
        permanencia.setId(id);
        permanencia.setVeiculo(veiculo);
        permanencia.setEntrada(entrada);
        permanencia.setSaida(saida);
        return permanencia;
    }

    @Test
    void deveFazerCheckin() {
        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculo(1L)));
        when(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(1L)).thenReturn(false);
        when(permanenciaRepository.save(any(Permanencia.class))).thenAnswer(invocacao -> {
            Permanencia salvo = invocacao.getArgument(0);
            salvo.setId(10L);
            return salvo;
        });

        PermanenciaResponseDTO resposta = permanenciaService.checkin(requestDTO(1L));

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.veiculoId()).isEqualTo(1L);
        assertThat(resposta.entrada()).isNotNull();
        assertThat(resposta.saida()).isNull();
        assertThat(resposta.valor()).isNull();
        verify(permanenciaRepository).save(any(Permanencia.class));
    }

    @Test
    void deveLancarExcecaoQuandoVeiculoNaoExiste() {
        when(veiculoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> permanenciaService.checkin(requestDTO(99L)))
                .isInstanceOf(VeiculoNaoEncontradoException.class);

        verify(permanenciaRepository, never()).save(any(Permanencia.class));
    }

    @Test
    void deveLancarExcecaoQuandoVeiculoJaTemPermanenciaAberta() {
        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculo(1L)));
        when(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(1L)).thenReturn(true);

        assertThatThrownBy(() -> permanenciaService.checkin(requestDTO(1L)))
                .isInstanceOf(PermanenciaJaAbertaException.class);

        verify(permanenciaRepository, never()).save(any(Permanencia.class));
    }

    @Test
    void deveFazerCheckout() {
        Veiculo veiculo = veiculo(1L);
        Permanencia aberta = permanencia(10L, veiculo, LocalDateTime.now().minusMinutes(150), null);

        when(permanenciaRepository.findById(10L)).thenReturn(Optional.of(aberta));
        when(permanenciaRepository.save(any(Permanencia.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PermanenciaResponseDTO resposta = permanenciaService.checkout(10L);

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.veiculoId()).isEqualTo(1L);
        assertThat(resposta.saida()).isNotNull();
        assertThat(resposta.valor()).isEqualByComparingTo(new BigDecimal("30.00"));
        verify(permanenciaRepository).save(any(Permanencia.class));
    }

    @Test
    void deveLancarExcecaoQuandoCheckoutDePermanenciaInexistente() {
        when(permanenciaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> permanenciaService.checkout(99L))
                .isInstanceOf(PermanenciaNaoEncontradaException.class);

        verify(permanenciaRepository, never()).save(any(Permanencia.class));
    }

    @Test
    void deveLancarExcecaoQuandoCheckoutDePermanenciaJaFinalizada() {
        Permanencia fechada = permanencia(
                10L,
                veiculo(1L),
                LocalDateTime.now().minusHours(3),
                LocalDateTime.now().minusHours(1));

        when(permanenciaRepository.findById(10L)).thenReturn(Optional.of(fechada));

        assertThatThrownBy(() -> permanenciaService.checkout(10L))
                .isInstanceOf(PermanenciaJaFinalizadaException.class);

        verify(permanenciaRepository, never()).save(any(Permanencia.class));
    }
}
