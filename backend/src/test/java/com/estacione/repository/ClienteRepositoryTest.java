package com.estacione.repository;

import com.estacione.model.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private TestEntityManager em;

    private Cliente persistir(String nome, String email, String telefone) {
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setEmail(email);
        cliente.setTelefone(telefone);
        return em.persistAndFlush(cliente);
    }

    @Test
    void deveDetectarEmailCadastrado() {
        persistir("Marco", "marco@teste.com", "11999999999");

        assertThat(clienteRepository.existsByEmail("marco@teste.com")).isTrue();
        assertThat(clienteRepository.existsByEmail("outro@teste.com")).isFalse();
    }

    @Test
    void deveIgnorarOProprioIdNaVerificacaoDeEmail() {
        Cliente marco = persistir("Marco", "marco@teste.com", "11999999999");
        persistir("Ana", "ana@teste.com", "11888888888");

        assertThat(clienteRepository.existsByEmailAndIdNot("marco@teste.com", marco.getId())).isFalse();
        assertThat(clienteRepository.existsByEmailAndIdNot("marco@teste.com", 999L)).isTrue();
    }

    @Test
    void devePersistirEBuscarCliente() {
        Cliente salvo = persistir("Marco", "marco@teste.com", "11999999999");
        em.clear();

        Optional<Cliente> encontrado = clienteRepository.findById(salvo.getId());

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Marco");
        assertThat(encontrado.get().getEmail()).isEqualTo("marco@teste.com");
        assertThat(encontrado.get().getTelefone()).isEqualTo("11999999999");
    }
}
