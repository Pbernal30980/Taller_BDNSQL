package com.taller.library.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taller.library.application.SetupService;

@RestController
@RequestMapping("/api/v1/setup")
@Tag(name = "Setup", description = "API para la configuración y poblado de datos de prueba")
@RequiredArgsConstructor
@Profile("dev") // Este controlador solo estará activo en el perfil 'dev'
public class SetupController {

    private final SetupService setupService;

    @PostMapping("/populate")
    @Operation(summary = "Poblar la base de datos con libros de prueba",
               description = "Carga una lista predefinida de libros desde un archivo JSON. Este endpoint solo está disponible en el perfil de desarrollo.")
    @ApiResponse(responseCode = "200", description = "La base de datos se está poblando en segundo plano.")
    public ResponseEntity<String> populateDatabase() {
        // Se ejecuta de forma asíncrona para no bloquear la respuesta HTTP
        new Thread(() -> setupService.populateDatabase()).start();
        return ResponseEntity.ok("El proceso de poblado de la base de datos ha comenzado. Revisa los logs para ver el progreso.");
    }
}
