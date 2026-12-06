package com.estacione.repository;

import com.estacione.model.Cliente;
import com.estacione.model.Permanencia;
import com.estacione.model.Veiculo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PermanenciaRepositoryTest {

    @Autowired
    private PermanenciaRepository permanenciaRepository;

    @Autowired
    private TestEntityManager em;

    private Veiculo persistirVeiculo(String placa) {
        Cliente cliente = new Cliente();
        cliente.setNome("Dono");
        cliente.setEmail(placa + "@teste.com");
        cliente.setTelefone("11999999999");
        em.persist(cliente);

        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        veiculo.setModelo("Gol");
        veiculo.setCor("Prata");
        veiculo.setCliente(cliente);
        return em.persistAndFlush(veiculo);
    }

    private Permanencia persistirPermanencia(Veiculo veiculo, LocalDateTime saida) {
        Permanencia permanencia = new Permanencia();
        permanencia.setVeiculo(veiculo);
        permanencia.setEntrada(LocalDateTime.now().minusHours(2));
        permanencia.setSaida(saida);
        if (saida != null) {
            permanencia.setValor(new BigDecimal("20.00"));
        }
        return em.persistAndFlush(permanencia);
    }

    @Test
    void deveDetectarPermanenciaAbertaPorVeiculo() {
        Veiculo veiculo = persistirVeiculo("ABC1D23");
        persistirPermanencia(veiculo, null);

        assertThat(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(veiculo.getId())).isTrue();
    }

    @Test
    void deveRetornarFalseQuandoPermanenciaEstaFechada() {
        Veiculo veiculo = persistirVeiculo("ABC1D23");
        persistirPermanencia(veiculo, LocalDateTime.now());

        assertThat(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(veiculo.getId())).isFalse();
    }

    @Test
    void deveRetornarFalseQuandoVeiculoNaoTemPermanencia() {
        Veiculo veiculo = persistirVeiculo("ABC1D23");

        assertThat(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(veiculo.getId())).isFalse();
    }

    @Test
    void deveConsiderarApenasOVeiculoInformado() {
        Veiculo comAberta = persistirVeiculo("ABC1D23");
        Veiculo semAberta = persistirVeiculo("XYZ9K88");
        persistirPermanencia(comAberta, null);

        assertThat(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(comAberta.getId())).isTrue();
        assertThat(permanenciaRepository.existsByVeiculoIdAndSaidaIsNull(semAberta.getId())).isFalse();
    }
}
