package com.estacione.repository;

import com.estacione.model.Cliente;
import com.estacione.model.Veiculo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class VeiculoRepositoryTest {

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private TestEntityManager em;

    private Cliente persistirCliente(String nome, String email) {
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setEmail(email);
        cliente.setTelefone("11999999999");
        return em.persistAndFlush(cliente);
    }

    private Veiculo persistirVeiculo(String placa, Cliente dono) {
        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        veiculo.setModelo("Gol");
        veiculo.setCor("Prata");
        veiculo.setAno(2020);
        veiculo.setCliente(dono);
        return em.persistAndFlush(veiculo);
    }

    @Test
    void deveDetectarPlacaCadastrada() {
        Cliente dono = persistirCliente("Marco", "marco@teste.com");
        persistirVeiculo("ABC1D23", dono);

        assertThat(veiculoRepository.existsByPlaca("ABC1D23")).isTrue();
        assertThat(veiculoRepository.existsByPlaca("XYZ9K88")).isFalse();
    }

    @Test
    void deveIgnorarOProprioIdNaVerificacaoDePlaca() {
        Cliente dono = persistirCliente("Marco", "marco@teste.com");
        Veiculo veiculo = persistirVeiculo("ABC1D23", dono);

        assertThat(veiculoRepository.existsByPlacaAndIdNot("ABC1D23", veiculo.getId())).isFalse();
        assertThat(veiculoRepository.existsByPlacaAndIdNot("ABC1D23", 999L)).isTrue();
    }

    @Test
    void deveDetectarVeiculosPorCliente() {
        Cliente dono = persistirCliente("Marco", "marco@teste.com");
        Cliente outro = persistirCliente("Ana", "ana@teste.com");
        persistirVeiculo("ABC1D23", dono);

        assertThat(veiculoRepository.existsByClienteId(dono.getId())).isTrue();
        assertThat(veiculoRepository.existsByClienteId(outro.getId())).isFalse();
    }

    @Test
    void deveMapearRelacionamentoComCliente() {
        Cliente dono = persistirCliente("Marco", "marco@teste.com");
        Veiculo salvo = persistirVeiculo("ABC1D23", dono);
        em.clear();

        Veiculo encontrado = veiculoRepository.findById(salvo.getId()).orElseThrow();

        assertThat(encontrado.getPlaca()).isEqualTo("ABC1D23");
        assertThat(encontrado.getCliente()).isNotNull();
        assertThat(encontrado.getCliente().getId()).isEqualTo(dono.getId());
    }
}
