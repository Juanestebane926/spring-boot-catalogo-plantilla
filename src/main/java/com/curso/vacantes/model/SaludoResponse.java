package com.curso.vacantes.model;

import java.time.LocalTime;

/** Respuesta que Spring convierte automáticamente a JSON. */
public record SaludoResponse(String mensaje, LocalTime hora) {
}
