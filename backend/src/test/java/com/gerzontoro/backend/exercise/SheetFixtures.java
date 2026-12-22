package com.gerzontoro.backend.exercise;

/** EX-39: la ficha mínima que acepta el servidor. */
final class SheetFixtures {

    /** Los cuatro obligatorios respondidos con "NO DEFINIDO": se aceptan y siguen contando como pendientes. */
    static final String REQUIRED_NOT_DEFINED = "\"who_leads\":\"NO DEFINIDO\",\"contact_it_name\":\"NO DEFINIDO\","
            + "\"contact_it_phone\":\"NO DEFINIDO\",\"backup_location\":\"NO DEFINIDO\"";

    /** Cuerpo de PUT /sheet con esas respuestas. */
    static final String MINIMAL_SHEET = "{\"answers\":{" + REQUIRED_NOT_DEFINED + "}}";

    private SheetFixtures() {}
}
