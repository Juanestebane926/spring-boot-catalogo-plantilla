package com.curso.vacantes;

import com.curso.vacantes.dto.CategoriaRequest;
import com.curso.vacantes.dto.CategoriaResponse;
import com.curso.vacantes.dto.VacanteRequest;
import com.curso.vacantes.dto.VacanteResponse;
import com.curso.vacantes.exception.CategoriaConVacantesException;
import com.curso.vacantes.service.CategoriaService;
import com.curso.vacantes.service.VacanteService;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class VacantesApplicationTests {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private VacanteService vacanteService;

    @Test
    void testCrearYBuscarCategoria() {
        CategoriaResponse categoria = categoriaService.crear(new CategoriaRequest("Educación"));
        assertNotNull(categoria.getId());
        assertEquals("Educación", categoria.getNombre());

        CategoriaResponse encontrada = categoriaService.buscarPorId(categoria.getId());
        assertEquals("Educación", encontrada.getNombre());
    }

    @Test
    void testCrearVacanteConCategoriaYFiltrar() {
        CategoriaResponse catTech = categoriaService.crear(new CategoriaRequest("Tecnología Test"));

        VacanteResponse vacante = vacanteService.crear(new VacanteRequest(
                "Desarrollador Spring Boot",
                "Acme Corp",
                "Crear servicios REST escalables",
                catTech.getId()
        ));

        assertNotNull(vacante.getId());
        assertEquals(catTech.getId(), vacante.getCategoriaId());
        assertEquals("Tecnología Test", vacante.getCategoriaNombre());

        // Filtrar por categoriaId
        List<VacanteResponse> porCat = vacanteService.listar(catTech.getId(), null);
        assertFalse(porCat.isEmpty());
        assertEquals("Desarrollador Spring Boot", porCat.get(0).getTitulo());

        // Filtrar por empresa
        List<VacanteResponse> porEmpresa = vacanteService.listar(null, "Acme");
        assertFalse(porEmpresa.isEmpty());
        assertEquals("Acme Corp", porEmpresa.get(0).getEmpresa());
    }

    @Test
    void testReglaDeNegocioNoPermiteEliminarCategoriaConVacantes() {
        CategoriaResponse cat = categoriaService.crear(new CategoriaRequest("Marketing"));

        vacanteService.crear(new VacanteRequest(
                "Analista SEO Junior",
                "Agencia Digital",
                "Optimización de motores de búsqueda",
                cat.getId()
        ));

        // Debe lanzar CategoriaConVacantesException
        assertThrows(CategoriaConVacantesException.class, () -> {
            categoriaService.eliminar(cat.getId());
        });
    }

    @Test
    void testEliminarCategoriaSinVacantesExitoso() {
        CategoriaResponse catVacia = categoriaService.crear(new CategoriaRequest("Vacia"));
        assertDoesNotThrow(() -> categoriaService.eliminar(catVacia.getId()));
    }
}
