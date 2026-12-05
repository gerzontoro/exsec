package com.gerzontoro.backend;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class EventController {

    private static final ScenarioEvent FIRST = new ScenarioEvent(
            1, "08:30", "El adjunto",
            "Operaciones cuenta que el viernes abrió un archivo adjunto a un correo, llamado \"orden de compra urgente\". Hoy su computador está lento y algunos archivos tienen nombres extraños.",
            "¿Qué hacen primero?",
            List.of(
                    new ScenarioEvent.Option("A", "Reiniciar el computador y observar"),
                    new ScenarioEvent.Option("B", "Pedir a TI que lo revise a distancia, con el computador conectado"),
                    new ScenarioEvent.Option("C", "Desconectarlo de la red (sacar el cable y apagar el Wi-Fi, sin apagarlo) y avisar a TI")));

    @GetMapping("/api/events/{number}")
    public ScenarioEvent event(@PathVariable int number) {
        if (number != FIRST.number()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return FIRST;
    }
}