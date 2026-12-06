package com.estacione.controller;

import com.estacione.dto.VeiculoRequestDTO;
import com.estacione.dto.VeiculoResponseDTO;
import com.estacione.exception.ClienteNaoEncontradoException;
import com.estacione.exception.PlacaJaCadastradaException;
import com.estacione.exception.VeiculoNaoEncontradoException;
import com.estacione.service.VeiculoService;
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

@WebMvcTest(VeiculoController.class)
class VeiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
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

    private String json(Object objeto) throws Exception {
        return objectMapper.writeValueAsString(objeto);
    }

    @Test
    void deveCadastrarVeiculoERetornar201() throws Exception {
        VeiculoRequestDTO dto = requestDTO("ABC1D23", "Gol", "Prata", 2020, 1L);

        when(veiculoService.cadastrar(any(VeiculoRequestDTO.class)))
                .thenReturn(new VeiculoResponseDTO(10L, "ABC1D23", "Gol", "Prata", 2020, 1L));

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.placa").value("ABC1D23"))
                .andExpect(jsonPath("$.modelo").value("Gol"))
                .andExpect(jsonPath("$.clienteId").value(1));
    }

    @Test
    void deveRetornar400AoCadastrarDadosInvalidos() throws Exception {
        String corpoInvalido = "{\"placa\":\"\",\"modelo\":\"\",\"cor\":\"\",\"clienteId\":null}";

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());

        verifyNoInteractions(veiculoService);
    }

    @Test
    void deveRetornar409AoCadastrarPlacaDuplicada() throws Exception {
        VeiculoRequestDTO dto = requestDTO("ABC1D23", "Gol", "Prata", 2020, 1L);

        when(veiculoService.cadastrar(any(VeiculoRequestDTO.class)))
                .thenThrow(new PlacaJaCadastradaException("Placa ja cadastrada"));

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Placa ja cadastrada"));
    }

    @Test
    void deveRetornar404AoCadastrarVeiculoComClienteInexistente() throws Exception {
        VeiculoRequestDTO dto = requestDTO("ABC1D23", "Gol", "Prata", 2020, 99L);

        when(veiculoService.cadastrar(any(VeiculoRequestDTO.class)))
                .thenThrow(new ClienteNaoEncontradoException("Cliente nao encontrado"));

        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente nao encontrado"));
    }

    @Test
    void deveBuscarVeiculoPorIdERetornar200() throws Exception {
        when(veiculoService.buscarPorId(10L))
                .thenReturn(new VeiculoResponseDTO(10L, "ABC1D23", "Gol", "Prata", 2020, 1L));

        mockMvc.perform(get("/veiculos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.placa").value("ABC1D23"));
    }

    @Test
    void deveRetornar404AoBuscarVeiculoInexistente() throws Exception {
        when(veiculoService.buscarPorId(99L))
                .thenThrow(new VeiculoNaoEncontradoException("Veiculo nao encontrado"));

        mockMvc.perform(get("/veiculos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Veiculo nao encontrado"));
    }

    @Test
    void deveListarVeiculosERetornar200() throws Exception {
        when(veiculoService.listarTodos()).thenReturn(List.of(
                new VeiculoResponseDTO(10L, "ABC1D23", "Gol", "Prata", 2020, 1L),
                new VeiculoResponseDTO(11L, "XYZ9K88", "Onix", "Preto", 2022, 2L)));

        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].placa").value("ABC1D23"))
                .andExpect(jsonPath("$[1].placa").value("XYZ9K88"));
    }

    @Test
    void deveAtualizarVeiculoERetornar200() throws Exception {
        VeiculoRequestDTO dto = requestDTO("XYZ9K88", "Onix", "Preto", 2022, 2L);

        when(veiculoService.atualizar(any(Long.class), any(VeiculoRequestDTO.class)))
                .thenReturn(new VeiculoResponseDTO(10L, "XYZ9K88", "Onix", "Preto", 2022, 2L));

        mockMvc.perform(put("/veiculos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placa").value("XYZ9K88"))
                .andExpect(jsonPath("$.modelo").value("Onix"))
                .andExpect(jsonPath("$.clienteId").value(2));
    }

    @Test
    void deveRetornar400AoAtualizarComDadosInvalidos() throws Exception {
        String corpoInvalido = "{\"placa\":\"\",\"modelo\":\"\",\"cor\":\"\",\"clienteId\":null}";

        mockMvc.perform(put("/veiculos/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());

        verifyNoInteractions(veiculoService);
    }

    @Test
    void deveRetornar404AoAtualizarVeiculoInexistente() throws Exception {
        VeiculoRequestDTO dto = requestDTO("XYZ9K88", "Onix", "Preto", 2022, 2L);

        when(veiculoService.atualizar(any(Long.class), any(VeiculoRequestDTO.class)))
                .thenThrow(new VeiculoNaoEncontradoException("Veiculo nao encontrado"));

        mockMvc.perform(put("/veiculos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Veiculo nao encontrado"));
    }

    @Test
    void deveDeletarVeiculoERetornar204() throws Exception {
        doNothing().when(veiculoService).deletar(10L);

        mockMvc.perform(delete("/veiculos/10"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar404AoDeletarVeiculoInexistente() throws Exception {
        doThrow(new VeiculoNaoEncontradoException("Veiculo nao encontrado"))
                .when(veiculoService).deletar(99L);

        mockMvc.perform(delete("/veiculos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Veiculo nao encontrado"));
    }
}
