package com.taskflow.application.usecases;

import com.taskflow.application.ports.ProyectoRepositorioPuerto;
import com.taskflow.application.ports.TareaRepositorioPuerto;
import com.taskflow.application.ports.UserRepositoryPort;
import com.taskflow.domain.model.Proyecto;
import com.taskflow.domain.model.Tarea;
import com.taskflow.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListarTareasCasoUso {

    private final TareaRepositorioPuerto repositorioTarea;
    private final ProyectoRepositorioPuerto repositorioProyecto;
    private final UserRepositoryPort repositorioUsuario;

    public List<Tarea> ejecutar(String correoUsuario, String proyectoId) {

        User usuario = repositorioUsuario.findByEmail(correoUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Proyecto proyecto = repositorioProyecto.buscarPorId(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        String propietarioId = String.valueOf(proyecto.getPropietarioId());
        String usuarioId = String.valueOf(usuario.getId());

        boolean esPropietario = propietarioId.equals(usuarioId);
        boolean esMiembro = proyecto.getIdsMiembros() != null && proyecto.getIdsMiembros().stream()
                .anyMatch(m -> String.valueOf(m).equals(usuarioId));

        if (!esPropietario && !esMiembro) {
            throw new AccessDeniedException("No tienes permiso para ver las tareas de este proyecto");
        }

        return repositorioTarea.buscarPorProyectoId(proyectoId);
    }
}