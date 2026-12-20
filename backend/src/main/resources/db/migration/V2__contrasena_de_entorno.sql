-- EX-30: la contraseña de la variable EXSEC_FACILITATOR_PASSWORD solo se aplica cuando cambia.
-- Guarda el hash de la última que se aplicó desde la variable, para que un cambio hecho
-- desde la aplicación no se pierda en el siguiente reinicio. Null: nunca se aplicó (cuentas anteriores).
ALTER TABLE facilitator ADD COLUMN env_password_hash text;
