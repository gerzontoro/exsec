-- EX-39: cada contacto de la ficha pasa a tener nombre y teléfono por separado.
-- Lo ya escrito (un solo texto) queda en el nombre; el teléfono queda pendiente.
UPDATE sheet_answer SET field_key = field_key || '_name'
WHERE field_key IN ('contact_owner', 'contact_it', 'contact_billing', 'contact_internet', 'contact_bank');
