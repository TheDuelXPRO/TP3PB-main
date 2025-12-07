import org.example.suporte.dto.ChamadoDTO;
import org.example.suporte.exception.ValidacaoException;
import org.example.suporte.model.Chamado;
import org.example.suporte.repository.ChamadoRepository;
import org.example.suporte.service.ChamadoService;
import org.example.suporte.service.external.NotificacaoClient;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.mockito.Mockito;

public class ChamadoFuzzTest {

    @Property
    void naoDeveLancarExcecaoNaoTratadaComTitulosAleatorios(@ForAll("titulosEstranhos") String titulo) throws Exception {
        ChamadoRepository repository = Mockito.mock(ChamadoRepository.class);
        NotificacaoClient notificacaoClient = Mockito.mock(NotificacaoClient.class);

        Mockito.when(repository.save(Mockito.any())).thenAnswer(invocation -> {
            Chamado c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        ChamadoService service = new ChamadoService(repository, notificacaoClient);

        ChamadoDTO dto = new ChamadoDTO();
        dto.setTitulo(titulo);
        dto.setDescricao("descricao");
        dto.setPrioridade("ALTA");
        dto.setClienteEmail("a@a.com");
        dto.setStatus("ABERTO");

        try {
            service.criarChamado(dto);
        } catch (ValidacaoException e) {
        }
    }

    @Provide
    Arbitrary<String> titulosEstranhos() {
        return Arbitraries.strings()
                .ofMinLength(0)
                .ofMaxLength(300)
                .withChars('a', 'z', 'A', 'Z', '0', '9', '<', '>', '/', '\\', '&');
    }
}
