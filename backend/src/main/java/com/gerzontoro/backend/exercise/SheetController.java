package com.gerzontoro.backend.exercise;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** EX-22: ficha de emergencia de un ejercicio. Se puede guardar de nuevo para corregirla. */
@RestController
class SheetController {

    record SheetRequest(Map<String, String> answers) {}

    record SavedSheet(List<String> pending) {}

    private final SheetService sheets;

    SheetController(SheetService sheets) {
        this.sheets = sheets;
    }

    @PutMapping("/api/exercises/{id}/sheet")
    ResponseEntity<SavedSheet> save(@PathVariable long id, @RequestBody SheetRequest body,
                                    Authentication authentication) {
        // Sin "answers" no se guarda nada: un pedido mal formado no debe borrar la ficha.
        if (body.answers() == null || !SheetService.isValid(body.answers())) {
            return ResponseEntity.badRequest().build();
        }
        return sheets.save(id, authentication.getName(), body.answers())
                .map(pending -> ResponseEntity.ok(new SavedSheet(pending)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
