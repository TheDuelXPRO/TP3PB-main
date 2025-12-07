import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.example.suporte.dto.ChamadoDTO;
import org.example.suporte.exception.ErroExternoException;
import org.example.suporte.exception.ValidacaoException;
import org.example.suporte.model.Chamado;
import org.example.suporte.repository.ChamadoRepository;
import org.example.suporte.service.ChamadoService;
import org.example.suporte.service.external.NotificacaoClient;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    @Mock
    ChamadoRepository repository;

    @Mock
    NotificacaoClient notificacaoClient;

    @InjectMocks
    ChamadoService service;

    @Test
    void deveCriarChamadoComSucesso() throws Exception {
        ChamadoDTO dto = new ChamadoDTO();
        dto.setTitulo("Erro no sistema");
        dto.setDescricao("Tela branca ao logar");
        dto.setPrioridade("ALTA");
        dto.setClienteEmail("cliente@teste.com");
        dto.setStatus("ABERTO");

        when(repository.save(any())).thenAnswer(invocation -> {
            Chamado c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        Chamado chamado = service.criarChamado(dto);

        assertNotNull(chamado.getId());
        verify(notificacaoClient).enviarNotificacaoAbertura(chamado);
    }

    @Test
    void deveLancarValidacaoQuandoTituloVazio() {
        ChamadoDTO dto = new ChamadoDTO();
        dto.setTitulo("   ");
        dto.setDescricao("desc");
        dto.setPrioridade("ALTA");
        dto.setClienteEmail("c@c.com");
        dto.setStatus("ABERTO");

        assertThrows(ValidacaoException.class, () -> service.criarChamado(dto));
    }

    @Test
    void deveLancarErroExternoQuandoNotificacaoTimeout() throws Exception {
        ChamadoDTO dto = new ChamadoDTO();
        dto.setTitulo("Erro");
        dto.setDescricao("desc");
        dto.setPrioridade("ALTA");
        dto.setClienteEmail("c@c.com");
        dto.setStatus("ABERTO");

        when(repository.save(any())).thenAnswer(invocation -> {
            Chamado c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        doThrow(new TimeoutException("timeout")).when(notificacaoClient).enviarNotificacaoAbertura(any());

        assertThrows(ErroExternoException.class, () -> service.criarChamado(dto));
    }
}
