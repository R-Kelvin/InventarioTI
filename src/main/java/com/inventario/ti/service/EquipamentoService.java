package com.inventario.ti.service;

import com.inventario.ti.exception.EquipamentoNaoEncontradoException;
import com.inventario.ti.exception.NumeroSerieDuplicadoException;
import com.inventario.ti.model.Equipamento;
import com.inventario.ti.repository.EquipamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipamentoService {

    private static final Logger logger = LoggerFactory.getLogger(EquipamentoService.class);
    private final EquipamentoRepository repository;

    public EquipamentoService(EquipamentoRepository repository) {
        this.repository = repository;
    }

    public Equipamento cadastrar(Equipamento equipamento) {
        if (repository.existsByNumeroSerie(equipamento.getNumeroSerie())) {
            throw new NumeroSerieDuplicadoException(equipamento.getNumeroSerie());
        }
        try {
            Equipamento salvo = repository.save(equipamento);
            logger.info("Equipamento cadastrado. id={}", salvo.getId());
            return salvo;
        } catch (DataIntegrityViolationException ex) {
            // A restrição única do banco também protege contra gravações simultâneas.
            throw new NumeroSerieDuplicadoException(equipamento.getNumeroSerie());
        }
    }

    public List<Equipamento> listar() {
        return repository.findAll();
    }

    public Equipamento buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EquipamentoNaoEncontradoException(id));
    }

    public Equipamento atualizar(Long id, Equipamento dados) {
        Equipamento equipamento = buscarPorId(id);
        if (repository.existsByNumeroSerieAndIdNot(dados.getNumeroSerie(), id)) {
            throw new NumeroSerieDuplicadoException(dados.getNumeroSerie());
        }
        equipamento.setNome(dados.getNome());
        equipamento.setTipo(dados.getTipo());
        equipamento.setNumeroSerie(dados.getNumeroSerie());
        equipamento.setStatus(dados.getStatus());
        equipamento.setDataAquisicao(dados.getDataAquisicao());
        try {
            Equipamento salvo = repository.save(equipamento);
            logger.info("Equipamento atualizado. id={}", salvo.getId());
            return salvo;
        } catch (DataIntegrityViolationException ex) {
            throw new NumeroSerieDuplicadoException(dados.getNumeroSerie());
        }
    }

    public void excluir(Long id) {
        Equipamento equipamento = buscarPorId(id);
        repository.delete(equipamento);
        logger.info("Equipamento excluído. id={}", id);
    }
}
