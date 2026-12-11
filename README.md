
# Savora

## 1. Descripción del proyecto

Savora es una aplicación móvil desarrollada para facilitar el acceso a recetas de cocina mediante una interfaz sencilla y práctica. Permite a los usuarios explorar diferentes opciones de comida, consultar sus ingredientes y preparación, buscar recetas y guardar sus favoritas.

## 2. Objetivo

El objetivo de Savora es ofrecer una herramienta digital que ayude a las personas a encontrar ideas para preparar alimentos, organizar sus recetas favoritas y consultar contenido relacionado con la cocina desde un dispositivo Android.

## 3. Funcionalidades principales

- Registro de usuarios mediante correo electrónico y contraseña.
- Inicio de sesión y cierre de sesión.
- Recuperación de contraseña.
- Consulta de recetas de cocina.
- Exploración de recetas por categorías.
- Búsqueda de recetas.
- Consulta de ingredientes y preparación.
- Guardado y consulta de recetas favoritas.
- Sección de videos de cocina reproducidos dentro de la aplicación.
- Almacenamiento de información de usuarios y favoritos mediante Firebase.

## 4. Tecnologías utilizadas

- Kotlin: lenguaje utilizado para desarrollar la aplicación.
- Android Studio: entorno de desarrollo.
- Jetpack Compose: herramienta utilizada para construir las interfaces.
- Firebase Authentication: servicio para el registro e inicio de sesión.
- Cloud Firestore: base de datos en la nube.
- WebView: componente utilizado para mostrar contenido de video dentro de la aplicación.
- Git y GitHub: herramientas para el control de versiones y almacenamiento del código fuente.

## 5. Requisitos del sistema

Para ejecutar el proyecto se necesita:

- Android Studio.
- Android SDK compatible con la configuración del proyecto.
- Gradle.
- Un dispositivo Android o emulador compatible.
- Conexión a internet para utilizar los servicios de Firebase y consultar contenido en línea.
- Un proyecto de Firebase configurado para la aplicación.

## 6. Instalación y ejecución

1. Descargar o clonar el repositorio de Savora.
2. Abrir el proyecto desde Android Studio.
3. Esperar a que Gradle sincronice las dependencias.
4. Configurar el archivo de conexión de Firebase correspondiente al proyecto.
5. Seleccionar un dispositivo Android o emulador.
6. Ejecutar la aplicación desde Android Studio utilizando la opción Run.

## 7. Configuración de Firebase

Savora utiliza Firebase para administrar la autenticación de los usuarios y almacenar información en la nube.

Firebase Authentication permite registrar usuarios con correo electrónico y contraseña, iniciar sesión, cerrar sesión y solicitar recuperación de contraseña.

Cloud Firestore almacena la información relacionada con los usuarios y sus recetas favoritas. Para conectar otro entorno de desarrollo se debe configurar un proyecto de Firebase y agregar el archivo google-services.json correspondiente a la aplicación.

No se deben publicar contraseñas privadas, claves de cuentas de servicio ni credenciales administrativas.

## 8. Base de datos

**Servicio utilizado: Cloud Firestore (Firebase).**

La información se organiza de la siguiente manera:

**Colección: usuarios**

Cada documento utiliza como identificador el UID generado por Firebase Authentication.

Campos principales:
- nombre: nombre del usuario.
- correo: dirección de correo electrónico.

**Subcolección: favoritos**

Se encuentra dentro del documento de cada usuario:

usuarios/{uid}/favoritos/{recetaId}

Cada documento de favoritos se identifica mediante el ID de la receta y permite guardar y consultar las recetas seleccionadas por el usuario.

La aplicación trabaja con información de recetas que incluye:
- id
- nombre
- categoria
- emoji
- tiempo
- descripcion
- ingredientes
- preparacion

La lista general de recetas se encuentra definida en el código de la aplicación; Firestore se utiliza para almacenar los datos de usuarios y favoritos.

## 9. Uso y estructura del proyecto

**Uso de la aplicación**

El usuario puede registrarse o iniciar sesión para ingresar a Savora. Desde la pantalla principal puede consultar recetas, buscar opciones por nombre y categoría, revisar sus ingredientes y preparación, guardar recetas en favoritos y acceder a videos de cocina.

La sección de perfil permite consultar la sesión y cerrar sesión cuando sea necesario.

**Estructura general**

- app: contiene el código y los recursos de la aplicación Android.
- gradle: contiene archivos relacionados con la configuración de Gradle.
- build.gradle.kts: configuración de construcción del proyecto.
- settings.gradle.kts: configuración general del proyecto.
- google-services.json: configuración de conexión con Firebase.

**Proyecto:** Savora  
**Plataforma:** Android  
**Lenguaje:** Kotlin  
**Base de datos:** Cloud Firestore  
**Autenticación:** Firebase Authentication
