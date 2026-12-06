

# Clínica Veterinaria Patitas Sanas

Sistema de gestión de atenciones veterinarias desarrollado en Java 21, JavaFX y MySQL con arquitectura en capas (MVC y DAO). 
Proyecto correspondiente al Examen Final Transversal de Desarrollo Orientado a Objetos (DSY1102) en Duoc UC.

## Integrantes
- Jordana Aguilar (jordaguilar-prog)
- Ana Céspedes (anaCespedes-duoc)

## Arquitectura del Proyecto
- cl.duoc.patitassanas: Clases principales de arranque (MainApp.java y Launcher.java).
- cl.duoc.patitassanas.model: Entidades de dominio, herencia, polimorfismo y validaciones.
- cl.duoc.patitassanas.bbdd: Conexión centralizada JDBC y manejo de excepciones.
- cl.duoc.patitassanas.dao: Operaciones CRUD sobre MySQL mediante PreparedStatement.
- cl.duoc.patitassanas.controller: Controladores de interfaz gráfica y eventos.
- resources/cl/duoc/patitassanas: Vistas FXML y hoja de estilos CSS.

## Configuración de Base de Datos
1. Tener instalado JDK 21 y MySQL Server en localhost:3306.
2. Ejecutar el script patitas_sanas.sql en MySQL Workbench.
3. Verificar usuario y contraseña en ConexionBD.java.
D