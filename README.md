# AquaSur

Sistema de gestión de servicios para Lavandería AquaSur.

## Integrante

- Monserratt Cartes Rozas


## Asignatura

Desarrollo Orientado a Objetos DSY1102
Evaluación Final Transversal
Duoc UC

## Descripción

Aplicación de escritorio destinada a gestionar clientes y órdenes de servicio de una lavandería, permitiendo calcular los valores de los servicios y almacenar la información en una base de datos.

## Tecnologías

- Java 21
- JavaFX 21.0.6
- FXML
- Maven
- Scene Builder
- MySQL 8
- Git y GitHub

## Arquitectura

Las vistas FXML muestran los datos y los controladores reciben las acciones. El modelo aplica las reglas del negocio. Los controladores consultan `AquaSurRepository`, que llama a las interfaces DAO para guardar y recuperar datos de MySQL.

## Ejecución

1. Ejecutar `sql/01_crear_base.sql` en MySQL 8.
2. Abrir el proyecto en IntelliJ IDEA, seleccionar Java 21 y sincronizar Maven.
3. En la configuración de ejecución de `Launcher`, definir `AQUASUR_DB_USUARIO` y `AQUASUR_DB_CLAVE` con las credenciales de MySQL. La URL local predeterminada es `jdbc:mysql://localhost:3306/aquasur` y puede configurarse con `AQUASUR_DB_URL`.
4. Ejecutar `Launcher` y pulsar **Clientes** para abrir la gestión de clientes.

### Apache NetBeans

1. En **Archivo → Abrir proyecto**, seleccionar la carpeta que contiene `pom.xml`.
2. Usar JDK 21. Definir las mismas variables de MySQL en el entorno desde el que se ejecutará la aplicación.
3. Ejecutar el objetivo Maven `javafx:run` en el proyecto.

## Estado del proyecto

El módulo de clientes permite registrar, consultar, editar, eliminar y buscar clientes. El módulo de órdenes permite registrar ambos servicios, consultar el detalle y el cobro de cada orden, y editar, eliminar o marcar como entregadas las órdenes pendientes. La tabla se puede buscar por código o cliente y filtrar por estado. El resumen muestra la cantidad y el total de las órdenes visibles.
