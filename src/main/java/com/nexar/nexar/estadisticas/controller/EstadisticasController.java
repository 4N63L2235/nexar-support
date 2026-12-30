
package com.nexar.nexar.estadisticas.controller;

import com.nexar.nexar.estadisticas.dto.EstadisticasResponse;
import com.nexar.nexar.estadisticas.service.EstadisticasService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasController {

    private final EstadisticasService estadisticasService;

    public EstadisticasController(EstadisticasService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

    @GetMapping
    public EstadisticasResponse obtenerEstadisticas() {
        return estadisticasService.obtenerEstadisticas();
    }
}
