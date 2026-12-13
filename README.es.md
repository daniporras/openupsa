# OpenUPSA

[English](README.md)

Mi trabajo de fin de grado en Ingeniería Informática en la Universidad Pontificia de Salamanca: reunir en una sola base de datos información de investigación que estaba dispersa y hacerla fácil de consultar. **Calificado con un 9,4 sobre 10.**

> Esto es una presentación del proyecto, no su código completo. El repositorio original es privado porque contiene datos de terceros. La web pública ya no está en línea.

## El problema

La información sobre la investigación de una universidad está en muchos sitios: currículos en PDF, páginas web, bases de datos de publicaciones y el repositorio de tesis. Para responder a algo sencillo, como quién participa en un proyecto o qué ha publicado un grupo, había que consultarlos uno a uno.

## Qué construí

| Parte | Qué hace | Tecnología |
| --- | --- | --- |
| Aplicación de escritorio | Importa, revisa, edita y exporta los datos | Java, Swing, Maven |
| Importación de currículos | Lee currículos académicos en PDF con el formato normalizado CVN | Apache PDFBox |
| Importación web | Recoge los grupos de investigación de páginas web | jsoup |
| Fuentes externas | Consulta publicaciones y tesis mediante API | Scopus, SUMMA |
| Base de datos | Relaciona personas, grupos, proyectos, publicaciones y tesis | MySQL |
| Web pública | Muestra perfiles, grupos, proyectos, publicaciones y estadísticas | PHP, JavaScript |
| Pantalla de consulta semántica | Prototipo para consultar los datos con SPARQL y términos de CERIF | SPARQL |

[CERIF](https://eurocris.org/services/main-features-cerif) es el modelo europeo para describir información de investigación.

## Capturas

Muestran la aplicación y la web originales, con datos inventados y una base de datos simulada. He quitado los logotipos y las fotos de la universidad. Los totales de la parte superior de la web son cifras fijas de la página original.

**Importación de un currículo académico en PDF**

![Pantalla de importación con los datos de una investigadora inventada](images/cv-import.png)

**Prototipo de consulta semántica**

![Pantalla con una consulta SPARQL que usa términos de CERIF](images/semantic-query.png)

**Web: portada**

![Portada con investigadores y grupos de investigación inventados](images/website-home.png)

**Web: ficha de un investigador**

![Ficha de una investigadora inventada, con proyectos y publicaciones](images/website-researcher.png)

## Cómo encajan las piezas

```mermaid
flowchart LR
    CV[Currículos en PDF] --> APP[Aplicación Java]
    WEB[Páginas web] --> APP
    API[Scopus y SUMMA] --> APP
    APP <--> DB[(MySQL)]
    DB --> SITE[Web en PHP]
    APP --> CSV[Exportación CSV]
    APP -. prototipo .-> SPARQL[Servidor SPARQL]
```

## Datos principales

```mermaid
erDiagram
    PERSONA }o--o{ PROYECTO : "participa en"
    PERSONA }o--o{ "PUBLICACIÓN" : escribe
    PERSONA }o--o{ TESIS : dirige
    PERSONA }o--o{ GRUPO : "pertenece a"
```

Es una vista simplificada. «Tesis» incluye los trabajos de grado, de máster y de doctorado.

## Ejemplos de código

He reescrito tres partes del original para este repositorio y he corregido problemas que encontré al volver al código. Solo usan Java estándar y datos inventados.

| Ejemplo | Antes | Ahora |
| --- | --- | --- |
| [CvnTextParser](examples/src/openupsa/CvnTextParser.java) | Buscaba las etiquetas en cualquier parte de la línea y mostraba datos personales en la consola | Busca las etiquetas al principio de la línea y descarta documentos de identidad, fechas de nacimiento y teléfonos |
| [ResearcherRepository](examples/src/openupsa/ResearcherRepository.java) | Un guardado tenía 14 columnas y 13 valores, y algunas consultas de la web incluían texto de la URL | Todos los valores son parámetros, y una prueba compara columnas y valores |
| [SparqlClient](examples/src/openupsa/SparqlClient.java) | La consulta escrita no llegaba al servidor | Envía la consulta, con límites de tiempo y control de errores |

El ejemplo del currículo parte del texto ya extraído del PDF.

### Ejecutar las pruebas

Necesitas JDK 17 o posterior. Desde la raíz del repositorio:

```bash
javac --release 17 -encoding UTF-8 -d out examples/src/openupsa/*.java examples/test/openupsa/*.java
java -cp out openupsa.ExamplesTest
```

Las pruebas usan una base de datos simulada y un servidor local, así que no hay que instalar ni configurar nada más.

## Qué haría hoy de otra forma

- Mantener las contraseñas y las claves de API fuera del código desde el primer día.
- Escribir pruebas automáticas, sobre todo para las importaciones.
- Compartir una plantilla entre las páginas web en lugar de copiarlas.
- Separar la lógica de importación de las ventanas de la aplicación.
- Guardar solo los datos personales que el proyecto necesite de verdad.

## Autor

Daniel Porras · [GitHub](https://github.com/daniporras) · [LinkedIn](https://www.linkedin.com/in/daniporras)

Es un repositorio personal. No es una publicación oficial de la universidad.
