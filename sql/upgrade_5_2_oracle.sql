-- Oracle XE: ejecutar SOLO sobre una instalación 5.1, después de respaldo y con el backend detenido.
-- Si la columna ya existe, omitir el primer ALTER. No ejecutar en una base recién creada por Hibernate.
ALTER TABLE JUEGOS ADD (CODIGO_COMPLETO CLOB);
UPDATE JUEGOS SET CODIGO_COMPLETO = TO_CLOB(CODIGO) WHERE CODIGO IS NOT NULL AND CODIGO_COMPLETO IS NULL;
ALTER TABLE JUEGOS MODIFY (PRECIO NUMBER(38,2));
ALTER TABLE DETALLES_PEDIDO MODIFY (PRECIO_UNITARIO NUMBER(38,2), SUBTOTAL NUMBER(38,2));
ALTER TABLE PEDIDOS MODIFY (TOTAL NUMBER(38,2));
COMMIT;
-- Comprobar user_tab_columns y volver a iniciar el servicio. No borra registros.
