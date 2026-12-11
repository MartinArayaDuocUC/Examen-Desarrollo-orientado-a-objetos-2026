# Lavandería Exprés CleanUp

Aplicación de escritorio desarrollada en **Java**, **JavaFX** y **MySQL** bajo arquitectura **MVC + DAO + Repository** para la gestión integral de clientes y pedidos de lavandería (lavado normal por kilogramos y lavado en seco por cantidad de prendas).

---

## Requisitos Previos

* **JDK 21** (configurado con compatibilidad de compilación Java 9+).
* **Apache Maven 3.8+** (incluido o gestionado desde IntelliJ IDEA).
* **MySQL Server 8.0+** (probado en MySQL 8.4.0) y **MySQL Workbench**.

---

## Configuración de la Base de Datos (MySQL)

1. Abre **MySQL Workbench** y conéctate a tu servidor local.
2. Abre y ejecuta el script SQL ubicado en:
   ```text
   database/Lavanderia.sql