package cl.duoc.modoguardian.operaciones.controller;

import cl.duoc.modoguardian.operaciones.dto.ResumenResponse;
import cl.duoc.modoguardian.operaciones.service.ResumenService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resumen")
public class ResumenController {

    private final ResumenService service;

    public ResumenController(ResumenService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERADOR')")
    public ResumenResponse resumen() {
        return service.obtener();
    }
}
