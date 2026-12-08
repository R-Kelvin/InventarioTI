package com.inventario.ti.controller;

import com.inventario.ti.exception.EquipamentoNaoEncontradoException;
import com.inventario.ti.model.Equipamento;
import com.inventario.ti.service.EquipamentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EquipamentoController.class)
class EquipamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipamentoService service;

    @Test
    void cadastrar_deveRetornar201QuandoDadosForemValidos() throws Exception {
        when(service.cadastrar(any(Equipamento.class))).thenReturn(equipamento(1L));

        mockMvc.perform(post("/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Notebook",
                                  "tipo": "Computador",
                                  "numeroSerie": "NB-001",
                                  "status": "EM_USO",
                                  "dataAquisicao": "2024-01-15"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Notebook"));

        verify(service).cadastrar(any(Equipamento.class));
    }

    @Test
    void listar_deveRetornar200ComEquipamentos() throws Exception {
        when(service.listar()).thenReturn(List.of(equipamento(1L)));

        mockMvc.perform(get("/equipamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Notebook"));

        verify(service).listar();
    }

    @Test
    void buscarPorId_deveRetornar200QuandoEquipamentoExiste() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(equipamento(1L));

        mockMvc.perform(get("/equipamentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroSerie").value("NB-001"));

        verify(service).buscarPorId(1L);
    }

    @Test
    void buscarPorId_deveRetornar404QuandoEquipamentoNaoExiste() throws Exception {
        when(service.buscarPorId(99L))
                .thenThrow(new EquipamentoNaoEncontradoException(99L));

        mockMvc.perform(get("/equipamentos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro")
                        .value("Equipamento com ID 99 não encontrado."));

        verify(service).buscarPorId(99L);
    }

    @Test
    void atualizar_deveRetornar200QuandoDadosForemValidos() throws Exception {
        when(service.atualizar(eq(1L), any(Equipamento.class)))
                .thenReturn(equipamento(1L));

        mockMvc.perform(put("/equipamentos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Notebook",
                                  "tipo": "Computador",
                                  "numeroSerie": "NB-001",
                                  "status": "EM_USO",
                                  "dataAquisicao": "2024-01-15"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).atualizar(eq(1L), any(Equipamento.class));
    }

    @Test
    void excluir_deveRetornar204() throws Exception {
        doNothing().when(service).excluir(1L);

        mockMvc.perform(delete("/equipamentos/1"))
                .andExpect(status().isNoContent());

        verify(service).excluir(1L);
    }

    @Test
    void cadastrar_deveRetornar400QuandoNomeEstiverVazio() throws Exception {
        mockMvc.perform(post("/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "tipo": "Computador",
                                  "numeroSerie": "NB-001",
                                  "status": "EM_USO",
                                  "dataAquisicao": "2024-01-15"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    private Equipamento equipamento(Long id) {
        Equipamento equipamento = new Equipamento();
        equipamento.setId(id);
        equipamento.setNome("Notebook");
        equipamento.setTipo("Computador");
        equipamento.setNumeroSerie("NB-001");
        equipamento.setStatus(Equipamento.StatusEquipamento.EM_USO);
        equipamento.setDataAquisicao(LocalDate.of(2024, 1, 15));
        return equipamento;
    }
}
