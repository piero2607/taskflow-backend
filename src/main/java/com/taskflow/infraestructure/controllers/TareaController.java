package com.taskflow.infraestructure.controllers;

import com.taskflow.application.usecases.CrearTareasCasoUso;
import com.taskflow.application.usecases.ListarTareasCasoUso;
import com.taskflow.domain.model.Tarea;
import com.taskflow.infraestructure.controllers.dto.CrearTareaRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tareas")
@RequiredArgsConstructor
public class TareaController {

    private final CrearTareasCasoUso crearTareaCasoUso;
    private final ListarTareasCasoUso listarTareasCasoUso;

    @PostMapping
    public ResponseEntity<Tarea> crearTarea(@RequestBody CrearTareaRequest peticion, Authentication autenticacion) {
        String correoUsuario = autenticacion.getName();
        Tarea nuevaTarea = crearTareaCasoUso.ejecutar(
                correoUsuario,
                peticion.getProyectoId(),
                peticion.getTitulo(),
                peticion.getDescripcion(),
                peticion.getPrioridad(),
                peticion.getFechaLimite()
        );
        return ResponseEntity.ok(nuevaTarea);
    }

    @GetMapping("/proyecto/{proyectoId}")
    public ResponseEntity<List<Tarea>> listarPorProyecto(
            @PathVariable String proyectoId,
            Authentication autenticacion) {
        String correoUsuario = autenticacion.getName();
        List<Tarea> tareas = listarTareasCasoUso.ejecutar(correoUsuario, proyectoId);
        return ResponseEntity.ok(tareas);
    }
}