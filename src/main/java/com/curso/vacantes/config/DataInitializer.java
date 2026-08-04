package com.curso.vacantes.config;

import com.curso.vacantes.model.Vacante;
import com.curso.vacantes.repository.VacanteRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga dos filas para poder probar GET sin crear datos manualmente. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final VacanteRepository vacanteRepository;

    public DataInitializer(VacanteRepository vacanteRepository) {
        this.vacanteRepository = vacanteRepository;
    }

    @Override
    public void run(String... args) {
        if (vacanteRepository.count() == 0) {
            vacanteRepository.saveAll(List.of(
                    new Vacante(
                            "Desarrollador Java Junior",
                            "Tech Colombia",
                            "Apoyar el desarrollo de APIs con Spring Boot"
                    ),
                    new Vacante(
                            "Practicante de desarrollo",
                            "Software Escolar",
                            "Aprender y colaborar con el equipo de producto"
                    )
            ));
        }
    }
}
