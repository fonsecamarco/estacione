package com.estacione.service;

import com.estacione.dto.ClienteRequestDTO;
import com.estacione.dto.ClienteResponseDTO;
import com.estacione.exception.ClienteComVeiculosException;
import com.estacione.exception.ClienteNaoEncontradoException;
import com.estacione.exception.EmailJaCadastradoException;
import com.estacione.model.Cliente;
import com.estacione.repository.ClienteRepository;
import com.estacione.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.ArrayList;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;

    public ClienteService(ClienteRepository clienteRepository, VeiculoRepository veiculoRepository) {
        this.clienteRepository = clienteRepository;
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional
    public ClienteResponseDTO cadastrar(ClienteRequestDTO dto) {

        if (clienteRepository.existsByEmail(dto.getEmail())) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());

        Cliente salvo = clienteRepository.save(cliente);

        return new ClienteResponseDTO(
                salvo.getId(),
                salvo.getNome(),
                salvo.getEmail(),
                salvo.getTelefone());
    }
    
    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTelefone());
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos() {

        List<Cliente> clientes = clienteRepository.findAll();

        List<ClienteResponseDTO> resposta = new ArrayList<>();

        for (Cliente c : clientes) {
            ClienteResponseDTO dto = new ClienteResponseDTO(c.getId(), c.getNome(), c.getEmail(), c.getTelefone());
            resposta.add(dto);
        }

        return resposta;
    }

    @Transactional
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        if (clienteRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }

        cliente.setNome(dto.getNome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());

        Cliente salvo = clienteRepository.save(cliente);

        return new ClienteResponseDTO(
                salvo.getId(),
                salvo.getNome(),
                salvo.getEmail(),
                salvo.getTelefone());
    }

    @Transactional
    public void deletar(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        if (veiculoRepository.existsByClienteId(id)) {
            throw new ClienteComVeiculosException("Impossível deletar cliente com veículo cadastrado");
        }

        clienteRepository.delete(cliente);
    }

}
