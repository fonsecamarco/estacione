package com.estacione.controller;

import com.estacione.dto.PermanenciaRequestDTO;
import com.estacione.dto.PermanenciaResponseDTO;
import com.estacione.exception.PermanenciaJaAbertaException;
import com.estacione.exception.PermanenciaJaFinalizadaException;
import com.estacione.exception.PermanenciaNaoEncontradaException;
import com.estacione.exception.VeiculoNaoEncontradoException;
import com.estacione.service.PermanenciaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PermanenciaController.class)
class PermanenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PermanenciaService permanenciaService;

    private PermanenciaRequestDTO requestDTO(Long veiculoId) {
        PermanenciaRequestDTO dto = new PermanenciaRequestDTO();
        dto.setVeiculoId(veiculoId);
        return dto;
    }

    private String json(Object objeto) throws Exception {
        return objectMapper.writeValueAsString(objeto);
    }

    @Test
    void deveFazerCheckinERetornar201() throws Exception {
        LocalDateTime entrada = LocalDateTime.of(2026, 1, 1, 8, 0);
        when(permanenciaService.checkin(any(PermanenciaRequestDTO.class)))
                .thenReturn(new PermanenciaResponseDTO(10L, 1L, entrada, null, null));

        mockMvc.perform(post("/permanencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requestDTO(1L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.veiculoId").value(1))
                .andExpect(jsonPath("$.entrada").exists())
                .andExpect(jsonPath("$.saida").isEmpty());
    }

    @Test
    void deveRetornar400AoCadastrarSemVeiculoId() throws Exception {
        mockMvc.perform(post("/permanencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());

        verifyNoInteractions(permanenciaService);
    }

    @Test
    void deveRetornar404AoCadastrarComVeiculoInexistente() throws Exception {
        when(permanenciaService.checkin(any(PermanenciaRequestDTO.class)))
                .thenThrow(new VeiculoNaoEncontradoException("Veiculo nao encontrado"));

        mockMvc.perform(post("/permanencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requestDTO(99L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Veiculo nao encontrado"));
    }

    @Test
    void deveRetornar409AoCadastrarComVeiculoJaAberto() throws Exception {
        when(permanenciaService.checkin(any(PermanenciaRequestDTO.class)))
                .thenThrow(new PermanenciaJaAbertaException("Veiculo ja possui permanencia aberta"));

        mockMvc.perform(post("/permanencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requestDTO(1L))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Veiculo ja possui permanencia aberta"));
    }

    @Test
    void deveFazerCheckoutERetornar200() throws Exception {
        LocalDateTime entrada = LocalDateTime.of(2026, 1, 1, 8, 0);
        LocalDateTime saida = LocalDateTime.of(2026, 1, 1, 10, 30);
        when(permanenciaService.checkout(10L))
                .thenReturn(new PermanenciaResponseDTO(10L, 1L, entrada, saida, new BigDecimal("30.00")));

        mockMvc.perform(post("/permanencias/10/checkout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.saida").exists())
                .andExpect(jsonPath("$.valor").exists());
    }

    @Test
    void deveRetornar404AoCheckoutDePermanenciaInexistente() throws Exception {
        when(permanenciaService.checkout(99L))
                .thenThrow(new PermanenciaNaoEncontradaException("Permanencia nao encontrada"));

        mockMvc.perform(post("/permanencias/99/checkout"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Permanencia nao encontrada"));
    }

    @Test
    void deveRetornar409AoCheckoutDePermanenciaJaFinalizada() throws Exception {
        when(permanenciaService.checkout(10L))
                .thenThrow(new PermanenciaJaFinalizadaException("Permanencia ja finalizada"));

        mockMvc.perform(post("/permanencias/10/checkout"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Permanencia ja finalizada"));
    }
}
