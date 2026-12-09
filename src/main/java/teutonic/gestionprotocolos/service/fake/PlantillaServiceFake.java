
package teutonic.gestionprotocolos.service.fake;

import teutonic.gestionprotocolos.model.Analisis;
import teutonic.gestionprotocolos.model.AnalisisPlantilla;
import teutonic.gestionprotocolos.model.PlantillaFormulario;
import teutonic.gestionprotocolos.service.PlantillaService;

import java.util.List;
import java.util.Optional;

public class PlantillaServiceFake implements PlantillaService {

    private final List<PlantillaFormulario> formularios;

    public PlantillaServiceFake() {
        this.formularios = crearFormulariosFake();
    }

    @Override
    public Optional<PlantillaFormulario> buscarFormularioPorId(long id) {
        return formularios.stream()
                .filter(formulario -> formulario.idPlantilla() == id)
                .findFirst();
    }

    @Override
    public List<PlantillaFormulario> listarFormularios() {
        return formularios;
    }

    @Override
    public List<PlantillaFormulario> buscarFormulariosPorProducto(
            long idProducto
    ) {
        return formularios.stream()
                .filter(formulario ->
                        formulario.idProducto() != null
                                && formulario.idProducto() == idProducto
                )
                .toList();
    }

    private List<PlantillaFormulario> crearFormulariosFake() {

        return List.of(

                // PRODUCTOS
                crearPlantilla(
                        1, "Pollo entero (hisopado)", "PRODUCTO",
                        "Hisopado", "Hisopo estéril",
                        null, null, false,
                        "Coliformes", "E. coli"
                ),

                crearPlantilla(
                        2, "CMS", "PRODUCTO",
                        "Malaxado", "Malaxador",
                        25.0, null, false,
                        "Aerobios", "E. coli", "Salmonella", "Huesos"
                ),

                crearPlantilla(
                        3, "Suprema", "PRODUCTO",
                        "Malaxado", "Malaxador",
                        25.0, null, false,
                        "Aerobios", "E. coli", "Salmonella"
                ),

                crearPlantilla(
                        4, "Partes de Trozado", "PRODUCTO",
                        "Malaxado en bolsa estéril",
                        "Placas Petrifilm 3M",
                        22.5, null, false,
                        "Enterobacterias", "Staphylococcus", "Aerobios"
                ),

                crearPlantilla(
                        5, "Menudos de aves", "PRODUCTO",
                        "Malaxado en bolsa estéril",
                        "Placas Petrifilm 3M",
                        22.5, null, false,
                        "Enterobacterias", "Staphylococcus", "Aerobios"
                ),

                crearPlantilla(
                        6, "Garras y Tronquitos", "PRODUCTO",
                        "Malaxado en bolsa estéril",
                        "Placas Petrifilm 3M",
                        22.5, null, false,
                        "Enterobacterias", "Staphylococcus", "Aerobios"
                ),

                crearPlantilla(
                        7, "Piel de cogote", "PRODUCTO",
                        "Hisopado", "Hisopo estéril",
                        null, null, false,
                        "Salmonella spp"
                ),

                // HARINAS
                crearPlantilla(
                        8, "Harina de vísceras", "HARINA",
                        "Salmonella spp", "Placa selectiva",
                        25.0, null, false,
                        "Salmonella spp"
                ),

                crearPlantilla(
                        9, "Harina de plumas y sangre", "HARINA",
                        "Salmonella spp", "Placa selectiva",
                        25.0, null, false,
                        "Salmonella spp"
                ),

                // MONITOREO AMBIENTAL
                crearPlantilla(
                        10, "Aerobios ambiente", "AMBIENTAL",
                        "Recuento por contacto", "Placa de contacto",
                        null, 1.0, false,
                        "Aerobios"
                ),

                crearPlantilla(
                        11, "Listeria", "AMBIENTAL",
                        "PCR", "Equipo PCR",
                        null, null, false,
                        "Listeria"
                ),

                crearPlantilla(
                        12, "Mohos y levaduras", "AMBIENTAL",
                        "Hisopado de superficies", "Placa de contacto",
                        null, 1.0, false,
                        "Mohos", "Levaduras"
                )
        );
    }

    private PlantillaFormulario crearPlantilla(
            long id,
            String nombre,
            String familia,
            String metodo,
            String equipo,
            Double pesoMuestra,
            Double superficie,
            boolean usaNumero,
            String... nombresAnalisis
    ) {

        List<AnalisisPlantilla> analisis = java.util.stream.IntStream
                .range(0, nombresAnalisis.length)
                .mapToObj(i -> new AnalisisPlantilla(
                        new Analisis(
                                1000L + id * 100L + i,
                                nombresAnalisis[i],
                                "CUALITATIVO",
                                null
                        ),
                        i + 1,
                        null,
                        null,
                        null
                ))
                .toList();

        return new PlantillaFormulario(
                id,
                nombre,
                familia,
                null,
                metodo,
                equipo,
                pesoMuestra,
                superficie,
                usaNumero,
                analisis
        );
    }
}
