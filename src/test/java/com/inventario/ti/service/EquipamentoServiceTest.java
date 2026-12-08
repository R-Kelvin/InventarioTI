package com.inventario.ti.service;

import com.inventario.ti.exception.EquipamentoNaoEncontradoException;
import com.inventario.ti.exception.NumeroSerieDuplicadoException;
import com.inventario.ti.model.Equipamento;
import com.inventario.ti.model.Equipamento.StatusEquipamento;
import com.inventario.ti.repository.EquipamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipamentoServiceTest {

    @Mock
    private EquipamentoRepository repository;

    @InjectMocks
    private EquipamentoService service;

    @Test
    void cadastrar_deveSalvarEquipamentoQuandoNumeroDeSerieEstaDisponivel() {
        // Arrange
        Equipamento equipamento = equipamento(1L, "Notebook", "NB-001");
        when(repository.existsByNumeroSerie("NB-001")).thenReturn(false);
        when(repository.save(equipamento)).thenReturn(equipamento);

        // Act
        Equipamento resultado = service.cadastrar(equipamento);

        // Assert
        assertSame(equipamento, resultado);
        verify(repository).existsByNumeroSerie("NB-001");
        verify(repository).save(equipamento);
    }

    @Test
    void listar_deveRetornarTodosOsEquipamentosDoRepositorio() {
        // Arrange
        List<Equipamento> equipamentos = List.of(
                equipamento(1L, "Notebook", "NB-001"),
                equipamento(2L, "Monitor", "MO-002"));
        when(repository.findAll()).thenReturn(equipamentos);

        // Act
        List<Equipamento> resultado = service.listar();

        // Assert
        assertEquals(equipamentos, resultado);
        verify(repository).findAll();
    }

    @Test
    void buscarPorId_deveRetornarEquipamentoEncontrado() {
        // Arrange
        Equipamento equipamento = equipamento(7L, "Notebook", "NB-007");
        when(repository.findById(7L)).thenReturn(Optional.of(equipamento));

        // Act
        Equipamento resultado = service.buscarPorId(7L);

        // Assert
        assertSame(equipamento, resultado);
        verify(repository).findById(7L);
    }

    @Test
    void buscarPorId_deveLancarExcecaoQuandoEquipamentoNaoExiste() {
        // Arrange
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Act / Assert
        EquipamentoNaoEncontradoException excecao = assertThrows(
                EquipamentoNaoEncontradoException.class,
                () -> service.buscarPorId(99L));
        assertEquals("Equipamento com ID 99 não encontrado.", excecao.getMessage());
        verify(repository).findById(99L);
    }

    @Test
    void cadastrar_deveLancarExcecaoQuandoNumeroDeSerieJaExiste() {
        // Arrange
        Equipamento equipamento = equipamento(null, "Notebook", "NB-001");
        when(repository.existsByNumeroSerie("NB-001")).thenReturn(true);

        // Act / Assert
        NumeroSerieDuplicadoException excecao = assertThrows(
                NumeroSerieDuplicadoException.class,
                () -> service.cadastrar(equipamento));
        assertEquals("O número de série 'NB-001' já está cadastrado.", excecao.getMessage());
        verify(repository).existsByNumeroSerie("NB-001");
        verify(repository, never()).save(equipamento);
    }

    @Test
    void cadastrar_deveConverterViolacaoDeUnicidadeEmExcecaoDeDominio() {
        // Arrange
        Equipamento equipamento = equipamento(null, "Notebook", "NB-003");
        when(repository.existsByNumeroSerie("NB-003")).thenReturn(false);
        when(repository.save(equipamento)).thenThrow(new DataIntegrityViolationException("unique"));

        // Act / Assert
        assertThrows(NumeroSerieDuplicadoException.class, () -> service.cadastrar(equipamento));
        verify(repository).existsByNumeroSerie("NB-003");
        verify(repository).save(equipamento);
    }

    @Test
    void atualizar_deveAlterarDadosESalvarQuandoNumeroDeSerieEstaDisponivel() {
        // Arrange
        Equipamento existente = equipamento(4L, "Notebook antigo", "NB-004");
        Equipamento dados = equipamento(null, "Notebook novo", "NB-040");
        when(repository.findById(4L)).thenReturn(Optional.of(existente));
        when(repository.existsByNumeroSerieAndIdNot("NB-040", 4L)).thenReturn(false);
        when(repository.save(existente)).thenReturn(existente);

        // Act
        Equipamento resultado = service.atualizar(4L, dados);

        // Assert
        assertSame(existente, resultado);
        assertEquals("Notebook novo", resultado.getNome());
        assertEquals("NB-040", resultado.getNumeroSerie());
        assertEquals(dados.getTipo(), resultado.getTipo());
        assertEquals(dados.getStatus(), resultado.getStatus());
        assertEquals(dados.getDataAquisicao(), resultado.getDataAquisicao());
        verify(repository).findById(4L);
        verify(repository).existsByNumeroSerieAndIdNot("NB-040", 4L);
        verify(repository).save(existente);
    }

    @Test
    void atualizar_deveLancarExcecaoQuandoNumeroDeSeriePertenceAOutroEquipamento() {
        // Arrange
        Equipamento existente = equipamento(4L, "Notebook", "NB-004");
        Equipamento dados = equipamento(null, "Notebook alterado", "NB-005");
        when(repository.findById(4L)).thenReturn(Optional.of(existente));
        when(repository.existsByNumeroSerieAndIdNot("NB-005", 4L)).thenReturn(true);

        // Act / Assert
        assertThrows(NumeroSerieDuplicadoException.class, () -> service.atualizar(4L, dados));
        verify(repository).findById(4L);
        verify(repository).existsByNumeroSerieAndIdNot("NB-005", 4L);
    }

    @Test
    void atualizar_deveLancarExcecaoQuandoEquipamentoNaoExiste() {
        // Arrange
        Equipamento dados = equipamento(null, "Notebook", "NB-006");
        when(repository.findById(6L)).thenReturn(Optional.empty());

        // Act / Assert
        assertThrows(EquipamentoNaoEncontradoException.class, () -> service.atualizar(6L, dados));
        verify(repository).findById(6L);
    }

    @Test
    void excluir_deveRemoverEquipamentoEncontrado() {
        // Arrange
        Equipamento equipamento = equipamento(8L, "Monitor", "MO-008");
        when(repository.findById(8L)).thenReturn(Optional.of(equipamento));

        // Act
        service.excluir(8L);

        // Assert
        verify(repository).findById(8L);
        verify(repository).delete(equipamento);
    }

    @Test
    void excluir_deveLancarExcecaoQuandoEquipamentoNaoExiste() {
        // Arrange
        when(repository.findById(10L)).thenReturn(Optional.empty());

        // Act / Assert
        assertThrows(EquipamentoNaoEncontradoException.class, () -> service.excluir(10L));
        verify(repository).findById(10L);
    }

    private Equipamento equipamento(Long id, String nome, String numeroSerie) {
        Equipamento equipamento = new Equipamento();
        equipamento.setId(id);
        equipamento.setNome(nome);
        equipamento.setTipo("Computador");
        equipamento.setNumeroSerie(numeroSerie);
        equipamento.setStatus(StatusEquipamento.EM_USO);
        equipamento.setDataAquisicao(LocalDate.of(2024, 1, 15));
        return equipamento;
    }
}
