package com.estacione.service;

import com.estacione.dto.ClienteRequestDTO;
import com.estacione.dto.ClienteResponseDTO;
import com.estacione.exception.ClienteComVeiculosException;
import com.estacione.exception.ClienteNaoEncontradoException;
import com.estacione.exception.EmailJaCadastradoException;
import com.estacione.model.Cliente;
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
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private VeiculoRepository veiculoRepository;

    @InjectMocks
    private ClienteService clienteService;

    private ClienteRequestDTO requestDTO(String nome, String email, String telefone) {
        ClienteRequestDTO dto = new ClienteRequestDTO();
        dto.setNome(nome);
        dto.setEmail(email);
        dto.setTelefone(telefone);
        return dto;
    }

    private Cliente cliente(Long id, String nome, String email, String telefone) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNome(nome);
        cliente.setEmail(email);
        cliente.setTelefone(telefone);
        return cliente;
    }

    @Test
    void deveCadastrarCliente() {
        ClienteRequestDTO dto = requestDTO("Marco", "marco@teste.com", "11999999999");

        when(clienteRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocacao -> {
            Cliente salvo = invocacao.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        ClienteResponseDTO resposta = clienteService.cadastrar(dto);

        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.nome()).isEqualTo("Marco");
        assertThat(resposta.email()).isEqualTo("marco@teste.com");
        assertThat(resposta.telefone()).isEqualTo("11999999999");
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarEmailDuplicado() {
        ClienteRequestDTO dto = requestDTO("Marco", "marco@teste.com", "11999999999");

        when(clienteRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> clienteService.cadastrar(dto))
                .isInstanceOf(EmailJaCadastradoException.class);

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveBuscarClientePorId() {
        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente(1L, "Marco", "marco@teste.com", "11999999999")));

        ClienteResponseDTO resposta = clienteService.buscarPorId(1L);

        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.nome()).isEqualTo("Marco");
        assertThat(resposta.email()).isEqualTo("marco@teste.com");
    }

    @Test
    void deveLancarExcecaoAoBuscarClienteInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.buscarPorId(99L))
                .isInstanceOf(ClienteNaoEncontradoException.class);
    }

    @Test
    void deveListarClientes() {
        when(clienteRepository.findAll()).thenReturn(List.of(
                cliente(1L, "Marco", "marco@teste.com", "11999999999"),
                cliente(2L, "Ana", "ana@teste.com", "11888888888")));

        List<ClienteResponseDTO> resposta = clienteService.listarTodos();

        assertThat(resposta).hasSize(2);
        assertThat(resposta.get(0).nome()).isEqualTo("Marco");
        assertThat(resposta.get(1).nome()).isEqualTo("Ana");
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverClientes() {
        when(clienteRepository.findAll()).thenReturn(List.of());

        List<ClienteResponseDTO> resposta = clienteService.listarTodos();

        assertThat(resposta).isEmpty();
    }

    @Test
    void deveAtualizarCliente() {
        ClienteRequestDTO dto = requestDTO("Marco Atualizado", "marco.novo@teste.com", "11777777777");

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente(1L, "Marco", "marco@teste.com", "11999999999")));
        when(clienteRepository.existsByEmailAndIdNot(dto.getEmail(), 1L)).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ClienteResponseDTO resposta = clienteService.atualizar(1L, dto);

        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.nome()).isEqualTo("Marco Atualizado");
        assertThat(resposta.email()).isEqualTo("marco.novo@teste.com");
        assertThat(resposta.telefone()).isEqualTo("11777777777");
    }

    @Test
    void deveLancarExcecaoAoAtualizarClienteInexistente() {
        ClienteRequestDTO dto = requestDTO("Marco", "marco@teste.com", "11999999999");

        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.atualizar(99L, dto))
                .isInstanceOf(ClienteNaoEncontradoException.class);
    }

    @Test
    void deveLancarExcecaoAoAtualizarComEmailDeOutroCliente() {
        ClienteRequestDTO dto = requestDTO("Marco", "ocupado@teste.com", "11999999999");

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente(1L, "Marco", "marco@teste.com", "11999999999")));
        when(clienteRepository.existsByEmailAndIdNot(dto.getEmail(), 1L)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.atualizar(1L, dto))
                .isInstanceOf(EmailJaCadastradoException.class);

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deveDeletarClienteSemVeiculos() {
        Cliente existente = cliente(1L, "Marco", "marco@teste.com", "11999999999");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(veiculoRepository.existsByClienteId(1L)).thenReturn(false);

        clienteService.deletar(1L);

        verify(clienteRepository).delete(existente);
    }

    @Test
    void deveLancarExcecaoAoDeletarClienteInexistente() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.deletar(99L))
                .isInstanceOf(ClienteNaoEncontradoException.class);

        verify(clienteRepository, never()).delete(any(Cliente.class));
    }

    @Test
    void deveBloquearDelecaoDeClienteComVeiculos() {
        Cliente existente = cliente(1L, "Marco", "marco@teste.com", "11999999999");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(veiculoRepository.existsByClienteId(1L)).thenReturn(true);

        assertThatThrownBy(() -> clienteService.deletar(1L))
                .isInstanceOf(ClienteComVeiculosException.class);

        verify(clienteRepository, never()).delete(any(Cliente.class));
    }
}
