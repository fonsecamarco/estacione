package com.estacione.controller;

import com.estacione.dto.ClienteRequestDTO;
import com.estacione.dto.ClienteResponseDTO;
import com.estacione.exception.ClienteComVeiculosException;
import com.estacione.exception.ClienteNaoEncontradoException;
import com.estacione.exception.EmailJaCadastradoException;
import com.estacione.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ClienteService clienteService;

    private ClienteRequestDTO requestDTO(String nome, String email, String telefone) {
        ClienteRequestDTO dto = new ClienteRequestDTO();
        dto.setNome(nome);
        dto.setEmail(email);
        dto.setTelefone(telefone);
        return dto;
    }

    private String json(Object objeto) throws Exception {
        return objectMapper.writeValueAsString(objeto);
    }

    @Test
    void deveCadastrarClienteERetornar201() throws Exception {
        ClienteRequestDTO dto = requestDTO("Marco", "marco@teste.com", "11999999999");

        when(clienteService.cadastrar(any(ClienteRequestDTO.class)))
                .thenReturn(new ClienteResponseDTO(1L, "Marco", "marco@teste.com", "11999999999"));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Marco"))
                .andExpect(jsonPath("$.email").value("marco@teste.com"))
                .andExpect(jsonPath("$.telefone").value("11999999999"));
    }

    @Test
    void deveRetornar400AoCadastrarDadosInvalidos() throws Exception {
        String corpoInvalido = "{\"nome\":\"\",\"email\":\"invalido\",\"telefone\":\"\"}";

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());

        verifyNoInteractions(clienteService);
    }

    @Test
    void deveRetornar409AoCadastrarEmailDuplicado() throws Exception {
        ClienteRequestDTO dto = requestDTO("Marco", "marco@teste.com", "11999999999");

        when(clienteService.cadastrar(any(ClienteRequestDTO.class)))
                .thenThrow(new EmailJaCadastradoException("E-mail ja cadastrado"));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("E-mail ja cadastrado"));
    }

    @Test
    void deveBuscarClientePorIdERetornar200() throws Exception {
        when(clienteService.buscarPorId(1L))
                .thenReturn(new ClienteResponseDTO(1L, "Marco", "marco@teste.com", "11999999999"));

        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Marco"));
    }

    @Test
    void deveRetornar404AoBuscarClienteInexistente() throws Exception {
        when(clienteService.buscarPorId(99L))
                .thenThrow(new ClienteNaoEncontradoException("Cliente nao encontrado"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente nao encontrado"));
    }

    @Test
    void deveListarClientesERetornar200() throws Exception {
        when(clienteService.listarTodos()).thenReturn(List.of(
                new ClienteResponseDTO(1L, "Marco", "marco@teste.com", "11999999999"),
                new ClienteResponseDTO(2L, "Ana", "ana@teste.com", "11888888888")));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nome").value("Marco"))
                .andExpect(jsonPath("$[1].nome").value("Ana"));
    }

    @Test
    void deveAtualizarClienteERetornar200() throws Exception {
        ClienteRequestDTO dto = requestDTO("Marco Atualizado", "marco.novo@teste.com", "11777777777");

        when(clienteService.atualizar(any(Long.class), any(ClienteRequestDTO.class)))
                .thenReturn(new ClienteResponseDTO(1L, "Marco Atualizado", "marco.novo@teste.com", "11777777777"));

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Marco Atualizado"))
                .andExpect(jsonPath("$.email").value("marco.novo@teste.com"));
    }

    @Test
    void deveRetornar400AoAtualizarComDadosInvalidos() throws Exception {
        String corpoInvalido = "{\"nome\":\"\",\"email\":\"invalido\",\"telefone\":\"\"}";

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());

        verifyNoInteractions(clienteService);
    }

    @Test
    void deveRetornar404AoAtualizarClienteInexistente() throws Exception {
        ClienteRequestDTO dto = requestDTO("Marco", "marco@teste.com", "11999999999");

        when(clienteService.atualizar(any(Long.class), any(ClienteRequestDTO.class)))
                .thenThrow(new ClienteNaoEncontradoException("Cliente nao encontrado"));

        mockMvc.perform(put("/clientes/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente nao encontrado"));
    }

    @Test
    void deveDeletarClienteERetornar204() throws Exception {
        doNothing().when(clienteService).deletar(1L);

        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar404AoDeletarClienteInexistente() throws Exception {
        doThrow(new ClienteNaoEncontradoException("Cliente nao encontrado"))
                .when(clienteService).deletar(99L);

        mockMvc.perform(delete("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente nao encontrado"));
    }

    @Test
    void deveRetornar409AoDeletarClienteComVeiculos() throws Exception {
        doThrow(new ClienteComVeiculosException("Impossivel deletar cliente com veiculo cadastrado"))
                .when(clienteService).deletar(1L);

        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Impossivel deletar cliente com veiculo cadastrado"));
    }
}
