
package teutonic.gestionprotocolos.service.fake;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import teutonic.gestionprotocolos.model.PlantillaFormulario;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PlantillaServiceFakeTest {

    private PlantillaServiceFake servicio;

    @BeforeEach
    void setUp() {
        servicio = new PlantillaServiceFake();
    }

    @Test
    void debeListarTodosLosFormularios() {
        List<PlantillaFormulario> formularios =
                servicio.listarFormularios();

        assertEquals(12, formularios.size());
    }

    @Test
    void debeBuscarFormularioPorIdExistente() {
        Optional<PlantillaFormulario> resultado =
                servicio.buscarFormularioPorId(4);

        assertTrue(resultado.isPresent());
        assertEquals("Partes de Trozado",
                resultado.get().nombre());
    }

    @Test
    void debeRetornarVacioCuandoElIdNoExiste() {
        Optional<PlantillaFormulario> resultado =
                servicio.buscarFormularioPorId(999);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void cmsDebeContenerCuatroAnalisis() {
        PlantillaFormulario cms = servicio
                .buscarFormularioPorId(2)
                .orElseThrow();

        assertEquals(4, cms.analisis().size());
    }

    @Test
    void supremaDebeContenerTresAnalisis() {
        PlantillaFormulario suprema = servicio
                .buscarFormularioPorId(3)
                .orElseThrow();

        assertEquals(3, suprema.analisis().size());
    }

    @Test
    void listeriaDebeContenerUnAnalisis() {
        PlantillaFormulario listeria = servicio
                .buscarFormularioPorId(11)
                .orElseThrow();

        assertEquals(1, listeria.analisis().size());
        assertEquals(
                "Listeria",
                listeria.analisis().getFirst().analisis().nombre()
        );
    }

    @Test
    void debeMantenerElOrdenDeLosAnalisis() {
        PlantillaFormulario cms = servicio
                .buscarFormularioPorId(2)
                .orElseThrow();

        assertEquals("Aerobios",
                cms.analisis().get(0).analisis().nombre());

        assertEquals("E. coli",
                cms.analisis().get(1).analisis().nombre());

        assertEquals("Salmonella",
                cms.analisis().get(2).analisis().nombre());

        assertEquals("Huesos",
                cms.analisis().get(3).analisis().nombre());
    }
}
