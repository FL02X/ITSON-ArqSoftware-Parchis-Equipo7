# Parchís en red — Equipo 7 (Arquitectura de Software, ITSON)

Parchís para 2 a 4 jugadores, **una computadora por jugador**, con el estilo arquitectónico
**peer-to-peer** encapsulado en el subsistema de comunicación. Interfaz en Java Swing según los
storyboards de Figma; el perfil y las estadísticas de cada jugador se guardan en el MySQL de su
propia computadora.

| Caso de uso | Integrante |
|---|---|
| CU-01 Registrarse y unirse a la sala | Juan Pedro Gastelum Romero |
| CU-02 Iniciar partida | Diego González Domínguez |
| CU-03 Lanzar dados y mover ficha | Cesar Armando Gaxiola Ley |
| CU-04 Abandonar partida | Diego González Domínguez |
| CU-05 Terminar partida y registrar estadísticas | Hiddekel Yocupicio Ruiz |

## Componentes (un módulo Maven por componente, un .jar por módulo)

| Capa | Módulo | Contenido | Depende de |
|---|---|---|---|
| Presentación | `parchis-presentacion` | Pantallas Swing (MVC): `VentanaPrincipal`, vistas, `SalaModel`, `PartidaModel`, `ControlSala`, `ControlPartida` | dtos, interfaces, fabrica |
| Negocio | `parchis-fabrica` | `FabricaParchis`: la **única** clase que conoce las implementaciones | interfaces, sala, reglas, p2p, perfiles, datos, comunicacion-api |
| Negocio | `parchis-interfaces` | `IFachadaSala`, `IReglasParchisFachada`, `IInicioPartida`, observadores y excepciones | dtos |
| Negocio | `parchis-sala` | «subsystem» Sala: CU-01 y CU-02 (`FachadaSala`, validaciones) | interfaces, dtos, comunicacion-api, perfiles |
| Negocio | `parchis-reglas` | «subsystem» Reglas: CU-03, CU-04 y CU-05 (`FachadaReglas`, `Partida`, reglas del Parchís) | interfaces, dtos, comunicacion-api, perfiles |
| Negocio | `parchis-comunicacion-api` | «subsystem» Comunicación: `IComunicacion`, `IDescubrimientoSalas` | dtos |
| Negocio | `parchis-p2p` | Estilo peer-to-peer: `Peer` (TCP), `DescubrimientoUDP`, `ProtocoloP2P` | comunicacion-api, dtos |
| Negocio | `parchis-perfiles` | `PerfilBO` (objeto de negocio) | datos, dtos |
| Datos | `parchis-datos` | `IPerfilDAO`, `PerfilDAOMySQL`, `PerfilDAOMemoria`, `ConexionBD`, `sql/parchis.sql` | conector MySQL |
| Transversal | `parchis-dtos` | DTOs inmutables y serializables | — |

## Reglas implementadas

Dos dados; se avanza la suma con una ficha. Se sale de casa con un 5 (en un dado o en la suma).
Dobles: se vuelve a lanzar, y con barrera propia hay que abrirla; tres dobles seguidos regresan a
casa la última ficha movida. Comer una ficha rival fuera de seguro da 20 casillas; llegar a la meta
da 10. Dos fichas en una casilla forman barrera. Seguros: 5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63 y 68.
Pasillo de 7 casillas; si la suma alcanza la meta, la ficha entra. Gana quien mete sus 4 fichas o
quien queda solo cuando los demás abandonan.

## Requisitos

- JDK 8 o superior (probado con Temurin 21) y NetBeans con Maven.
- MySQL 8 (Server + Workbench) en **cada** computadora.
- Las computadoras en la misma red; permitir Java en el firewall de Windows.

## Configurar MySQL (una vez en cada computadora)

1. En Workbench: *File → Open SQL Script* → `parchis-datos/sql/parchis.sql` → ejecutar (rayo).
2. Copiar `db.properties.ejemplo` como `db.properties` en la carpeta del proyecto (o junto al .jar)
   y poner la contraseña de MySQL. **`db.properties` nunca se sube a GitHub** (está en `.gitignore`).
3. Verificar: `SELECT * FROM parchis.perfil;`

## Compilar y ejecutar

- NetBeans: clic derecho en **Parchis en Red** → *Clean and Build*. Cada módulo deja su .jar en su
  carpeta `target/`; `parchis-presentacion/target/parchis-juego.jar` trae todo para jugar.
- Ejecutar: clic derecho en `parchis-presentacion` → *Run*, o en una terminal
  `java -jar parchis-juego.jar` (con `db.properties` en la misma carpeta).

## Arrancar una partida

1. Cada jugador abre el juego en su computadora y escribe su nombre.
2. Uno elige **CREAR SALA**, el número de jugadores y comparte el **código de sala** de 5 dígitos.
3. Los demás eligen **UNIRSE A SALA** y escriben el código. Si la red bloquea la búsqueda, pueden
   escribir la IP y el puerto de la sala, por ejemplo `192.168.1.31:5000`.
4. Con al menos 2 jugadores, el anfitrión presiona **EMPEZAR PARTIDA**.
5. En su turno, cada jugador presiona **LANZAR DADOS** y hace clic en una de sus fichas marcadas.

Para probar en una sola computadora se pueden abrir varias ventanas: cada una toma un puerto libre
desde el 5000. Con `-Dparchis.modoPrueba=true` la ventana deja elegir los dados (solo para preparar
los casos de prueba).

## Consistencia entre pares (sin árbitro central)

- **Un solo escritor:** solo actúa la computadora del jugador en turno.
- **Los dados viajan:** el valor va en el mensaje `DADO`; las demás no vuelven a lanzar.
- **Acciones numeradas:** `DADO` y `MOVER` llevan un número consecutivo. Una acción adelantada
  espera a la que falta (llegan por conexiones distintas) y una repetida se descarta.
- **Sala con anfitrión:** quien crea la sala atiende las solicitudes de una en una y reparte los
  colores; `INICIAR` lleva la lista final para que todos empiecen igual.
