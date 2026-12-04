package com.estacione.service;

import com.estacione.dto.VeiculoRequestDTO;
import com.estacione.dto.VeiculoResponseDTO;
import com.estacione.exception.ClienteNaoEncontradoException;
import com.estacione.exception.PlacaJaCadastradaException;
import com.estacione.model.Cliente;
import com.estacione.model.Veiculo;
import com.estacione.repository.ClienteRepository;
import com.estacione.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.ArrayList;
import com.estacione.exception.VeiculoNaoEncontradoException;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;

    public VeiculoService(VeiculoRepository veiculoRepository, ClienteRepository clienteRepository) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public VeiculoResponseDTO cadastrar(VeiculoRequestDTO dto) {

        if (veiculoRepository.existsByPlaca(dto.getPlaca())) {
            throw new PlacaJaCadastradaException("Placa já cadastrada");
        }

        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(dto.getPlaca());
        veiculo.setModelo(dto.getModelo());
        veiculo.setCor(dto.getCor());
        veiculo.setAno(dto.getAno());
        veiculo.setCliente(cliente);
        Veiculo salvo = veiculoRepository.save(veiculo);

        return new VeiculoResponseDTO(
                salvo.getId(),
                salvo.getPlaca(),
                salvo.getModelo(),
                salvo.getCor(),
                salvo.getAno(),
                salvo.getCliente().getId()
        );
    }

    @Transactional(readOnly = true)
    public VeiculoResponseDTO buscarPorId(Long id) {

        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException("Veículo não encontrado"));

        return new VeiculoResponseDTO(
                veiculo.getId(),
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getCor(),
                veiculo.getAno(),
                veiculo.getCliente().getId());
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponseDTO> listarTodos() {

        List<Veiculo> veiculos = veiculoRepository.findAll();

        List<VeiculoResponseDTO> resposta = new ArrayList<>();

        for (Veiculo v : veiculos) {
            VeiculoResponseDTO dto = new VeiculoResponseDTO(v.getId(), v.getPlaca(), v.getModelo(), v.getCor(), v.getAno(), v.getCliente().getId());
            resposta.add(dto);
        }

        return resposta;
    }

    @Transactional
    public VeiculoResponseDTO atualizar(Long id, VeiculoRequestDTO dto) {

        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException("Veículo não encontrado"));

        if (veiculoRepository.existsByPlacaAndIdNot(dto.getPlaca(), id)) {
            throw new PlacaJaCadastradaException("Placa já cadastrada");
        }

        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        veiculo.setPlaca(dto.getPlaca());
        veiculo.setModelo(dto.getModelo());
        veiculo.setCor(dto.getCor());
        veiculo.setAno(dto.getAno());
        veiculo.setCliente(cliente);

        Veiculo salvo = veiculoRepository.save(veiculo);

        return new VeiculoResponseDTO(
                salvo.getId(),
                salvo.getPlaca(),
                salvo.getModelo(),
                salvo.getCor(),
                salvo.getAno(),
                salvo.getCliente().getId());
    }

    @Transactional
    public void deletar(Long id) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException("Veículo não encontrado"));

        veiculoRepository.delete(veiculo);
    }
}
