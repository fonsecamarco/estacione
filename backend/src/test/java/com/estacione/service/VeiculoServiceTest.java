package com.estacione.service;

import com.estacione.dto.VeiculoRequestDTO;
import com.estacione.dto.VeiculoResponseDTO;
import com.estacione.exception.ClienteNaoEncontradoException;
import com.estacione.exception.PlacaJaCadastradaException;
import com.estacione.exception.VeiculoNaoEncontradoException;
import com.estacione.model.Cliente;
import com.estacione.model.Veiculo;
import com.estacione.repository.ClienteRepository;
import com.estacione.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository veiculoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private VeiculoService veiculoService;

    private VeiculoRequestDTO requestDTO(String placa, String modelo, String cor, Integer ano, Long clienteId) {
        VeiculoRequestDTO dto = new VeiculoRequestDTO();
        dto.setPlaca(placa);
        dto.setModelo(modelo);
        dto.setCor(cor);
        dto.setAno(ano);
        dto.setClienteId(clienteId);
        return dto;
    }

    private Cliente cliente(Long id) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNome("Dono " + id);
        return cliente;
    }

    private Veiculo veiculo(Long id, String placa, Cliente cliente) {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(id);
        veiculo.setPlaca(placa);
        veiculo.setModelo("Gol");
        veiculo.setCor("Prata");
        veiculo.setAno(2020);
        veiculo.setCliente(cliente);
        return veiculo;
    }

    @Test
    void deveCadastrarVeiculo() {
        VeiculoRequestDTO dto = requestDTO("ABC1D23", "Gol", "Prata", 2020, 1L);

        when(veiculoRepository.existsByPlaca(dto.getPlaca())).thenReturn(false);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente(1L)));
        when(veiculoRepository.save(any(Veiculo.class))).thenAnswer(invocacao -> {
            Veiculo salvo = invocacao.getArgument(0);
            salvo.setId(10L);
            return salvo;
        });

        VeiculoResponseDTO resposta = veiculoService.cadastrar(dto);

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.placa()).isEqualTo("ABC1D23");
        assertThat(resposta.modelo()).isEqualTo("Gol");
        assertThat(resposta.ano()).isEqualTo(2020);
        assertThat(resposta.clienteId()).isEqualTo(1L);
        verify(veiculoRepository).save(any(Veiculo.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarPlacaDuplicada() {
        VeiculoRequestDTO dto = requestDTO("ABC1D23", "Gol", "Prata", 2020, 1L);

        when(veiculoRepository.existsByPlaca(dto.getPlaca())).thenReturn(true);

        assertThatThrownBy(() -> veiculoService.cadastrar(dto))
                .isInstanceOf(PlacaJaCadastradaException.class);

        verify(veiculoRepository, never()).save(any(Veiculo.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarVeiculoComClienteInexistente() {
        VeiculoRequestDTO dto = requestDTO("ABC1D23", "Gol", "Prata", 2020, 99L);

        when(veiculoRepository.existsByPlaca(dto.getPlaca())).thenReturn(false);
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> veiculoService.cadastrar(dto))
                .isInstanceOf(ClienteNaoEncontradoException.class);

        verify(veiculoRepository, never()).save(any(Veiculo.class));
    }

    @Test
    void deveBuscarVeiculoPorId() {
        when(veiculoRepository.findById(10L))
                .thenReturn(Optional.of(veiculo(10L, "ABC1D23", cliente(1L))));

        VeiculoResponseDTO resposta = veiculoService.buscarPorId(10L);

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.placa()).isEqualTo("ABC1D23");
        assertThat(resposta.clienteId()).isEqualTo(1L);
    }

    @Test
    void deveLancarExcecaoAoBuscarVeiculoInexistente() {
        when(veiculoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> veiculoService.buscarPorId(99L))
                .isInstanceOf(VeiculoNaoEncontradoException.class);
    }

    @Test
    void deveListarVeiculos() {
        when(veiculoRepository.findAll()).thenReturn(List.of(
                veiculo(10L, "ABC1D23", cliente(1L)),
                veiculo(11L, "XYZ9K88", cliente(2L))));

        List<VeiculoResponseDTO> resposta = veiculoService.listarTodos();

        assertThat(resposta).hasSize(2);
        assertThat(resposta.get(0).placa()).isEqualTo("ABC1D23");
        assertThat(resposta.get(1).placa()).isEqualTo("XYZ9K88");
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverVeiculos() {
        when(veiculoRepository.findAll()).thenReturn(List.of());

        List<VeiculoResponseDTO> resposta = veiculoService.listarTodos();

        assertThat(resposta).isEmpty();
    }

    @Test
    void deveAtualizarVeiculo() {
        VeiculoRequestDTO dto = requestDTO("XYZ9K88", "Onix", "Preto", 2022, 2L);

        when(veiculoRepository.findById(10L))
                .thenReturn(Optional.of(veiculo(10L, "ABC1D23", cliente(1L))));
        when(veiculoRepository.existsByPlacaAndIdNot(dto.getPlaca(), 10L)).thenReturn(false);
        when(clienteRepository.findById(2L)).thenReturn(Optional.of(cliente(2L)));
        when(veiculoRepository.save(any(Veiculo.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        VeiculoResponseDTO resposta = veiculoService.atualizar(10L, dto);

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.placa()).isEqualTo("XYZ9K88");
        assertThat(resposta.modelo()).isEqualTo("Onix");
        assertThat(resposta.cor()).isEqualTo("Preto");
        assertThat(resposta.ano()).isEqualTo(2022);
        assertThat(resposta.clienteId()).isEqualTo(2L);
    }

    @Test
    void deveLancarExcecaoAoAtualizarVeiculoInexistente() {
        VeiculoRequestDTO dto = requestDTO("XYZ9K88", "Onix", "Preto", 2022, 2L);

        when(veiculoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> veiculoService.atualizar(99L, dto))
                .isInstanceOf(VeiculoNaoEncontradoException.class);
    }

    @Test
    void deveLancarExcecaoAoAtualizarComPlacaDeOutroVeiculo() {
        VeiculoRequestDTO dto = requestDTO("XYZ9K88", "Onix", "Preto", 2022, 2L);

        when(veiculoRepository.findById(10L))
                .thenReturn(Optional.of(veiculo(10L, "ABC1D23", cliente(1L))));
        when(veiculoRepository.existsByPlacaAndIdNot(dto.getPlaca(), 10L)).thenReturn(true);

        assertThatThrownBy(() -> veiculoService.atualizar(10L, dto))
                .isInstanceOf(PlacaJaCadastradaException.class);

        verify(veiculoRepository, never()).save(any(Veiculo.class));
    }

    @Test
    void deveLancarExcecaoAoAtualizarVeiculoComClienteInexistente() {
        VeiculoRequestDTO dto = requestDTO("XYZ9K88", "Onix", "Preto", 2022, 99L);

        when(veiculoRepository.findById(10L))
                .thenReturn(Optional.of(veiculo(10L, "ABC1D23", cliente(1L))));
        when(veiculoRepository.existsByPlacaAndIdNot(dto.getPlaca(), 10L)).thenReturn(false);
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> veiculoService.atualizar(10L, dto))
                .isInstanceOf(ClienteNaoEncontradoException.class);

        verify(veiculoRepository, never()).save(any(Veiculo.class));
    }

    @Test
    void deveDeletarVeiculo() {
        Veiculo existente = veiculo(10L, "ABC1D23", cliente(1L));

        when(veiculoRepository.findById(10L)).thenReturn(Optional.of(existente));

        veiculoService.deletar(10L);

        verify(veiculoRepository).delete(existente);
    }

    @Test
    void deveLancarExcecaoAoDeletarVeiculoInexistente() {
        when(veiculoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> veiculoService.deletar(99L))
                .isInstanceOf(VeiculoNaoEncontradoException.class);

        verify(veiculoRepository, never()).delete(any(Veiculo.class));
    }
}
