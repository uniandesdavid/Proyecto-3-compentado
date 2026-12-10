1. Cómo está organizado el proyecto 

En ClubSeneca/src está el programa. Ahí están las clases del negocio, los controladores, la interfaz gráfica, la persistencia y las excepciones. En ClubSeneca/test están las pruebas JUnit. La carpeta datos tiene los archivos JSON usados para cargar la información inicial y guardar los cambios. En lib están las bibliotecas externas. 

Las bibliotecas que aparecen son org.json para trabajar con JSON, JFreeChart para dibujar las gráficas y JUnit para ejecutar pruebas. Hay código de Swing y AWT que forma parte de Java, por lo que no necesita una biblioteca externa adicional. 

No encontramos archivos .project ni .classpath en esta copia del ZIP. Para abrirla en Eclipse se puede crear un proyecto Java, usar src como carpeta de código, agregar los JAR de lib al Build Path y poner ClubSeneca como directorio de trabajo. Esto último importa porque el programa busca datos por una ruta relativa. 

2. Recorrido general del programa 

El inicio normal está en CentralInterfazGrafica.main(). Allí se usa SwingUtilities.invokeLater() para crear la ventana en el hilo de eventos de Swing. Después se construye CentralClubSeneca, que crea los objetos principales del club, y se abre VentanaPrincipal. 

Cuando la ventana inicia, llama a cargarInformacion() para leer los archivos JSON. Después muestra el login. Si el usuario entra correctamente, CentralClubSeneca.iniciarSesion() autentica las credenciales y crea el controlador que corresponde a su tipo de usuario. VentanaPrincipal usa ese controlador para mostrar el menú y las pantallas de ese rol. 

Cuando se presiona una opción en la pantalla, la interfaz lee los campos y llama a un método del controlador. El controlador consulta o modifica las clases del sistema, por ejemplo Tienda, CentralTorneos o CentralReservas. Luego la interfaz muestra el resultado o un mensaje de error. Al cerrar sesión o la ventana, se intenta guardar la información. 

En resumen, el recorrido habitual es: pantalla de Swing → controlador del usuario → clases del club → respuesta a la pantalla. La persistencia se encarga de escribir y reconstruir la información desde JSON. 

3. Paquete controladores 

Este paquete es el puente entre la interfaz y las clases que guardan la lógica del club. En lugar de que cada botón entre directamente a todas las colecciones, los controladores coordinan lo que hay que hacer. 

CentralClubSeneca: Es el punto central del programa. Crea las centrales de usuarios, jugadores, equipos, competencias, partidos, reservas, entrenamientos y torneos; también mantiene tienda, cafetería y persistencia. Maneja el usuario actual, inicia o cierra sesión y permite guardar y cargar datos. 

ControladorRol: Es la base de los controladores por rol. Tiene las operaciones comunes de consulta de torneos, detalle de torneos y cierre de sesión. Cada controlador concreto devuelve su tipo con getRol(). 

ControladorAdministrador: Reúne las operaciones del administrador: equipos, jugadores, inventarios, turnos, instalaciones, competencias, reportes, pagos, torneos y más. Sus métodos llaman a las clases que realmente manejan esos datos. También entrega el ControladorGraficas. 

ControladorUsuario: Contiene acciones generales de compra, consulta de puntos y bonos, alérgenos y consumo de bebidas. Revisa reglas como no acumular un bono con otros descuentos. 

ControladorSocio: Agrega a las funciones de usuario la consulta y reserva de instalaciones, la cancelación de reservas y el registro del resultado de partidos de práctica. 

ControladorEmpleado: Permite compartir códigos de descuento, pedir cambios de turno y sugerir artículos para la tienda o cafetería. 

ControladorEntrenador: Amplía las opciones de empleado con la creación de sesiones y el registro de asistencias y evaluaciones. También verifica que la sesión le corresponda al entrenador. 

ControladorParticipante: Maneja las operaciones de inscripción y retiro de torneos para estudiantes no socios y personas externas. Puede inscribir participantes individuales o parejas. 

ControladorGraficas: Prepara los datos para las cuatro gráficas: resultados de partidos, rendimiento de jugadores, asistencia a entrenamientos y distribución de compras. Esta clase calcula; los paneles de la interfaz dibujan. 

4. Paquete usuarios 

Aquí están los distintos tipos de personas que usan el club, los datos de su cuenta y la gestión de turnos. Se aprovecha la herencia para compartir lo que tienen en común. 

Usuario: Clase base con username y password. Incluye la verificación de login y el registro de bebidas compradas que todavía no se han consumido. 

Administrador: Representa al usuario con permisos administrativos. Identifica su tipo para que el sistema le asigne el controlador y la interfaz correctos. 

Socio: Guarda nombre, edad, puntos de fidelidad, descuentos y los jugadores relacionados con su cuenta. 

Empleado: Guarda un código de descuento, los turnos y los puntos de fidelidad. También registra a qué socios les compartió el código. 

Entrenador: Especialización de Empleado. Se identifica como entrenador para habilitar las opciones de entrenamientos. 

Fisioterapeuta: Especialización de Empleado. Conserva el comportamiento común del personal del club. 

EstudianteNoSocio: Usuario con nombre propio que puede participar en torneos sin tener todas las funciones de un socio. 

PersonaExterna: Usuario registrado como externo al club. Puede consultar torneos y usar las opciones de participante. 

CentralUsuarios: Guarda y busca usuarios. Autentica cuentas, asigna turnos, administra solicitudes de cambios y coordina puntos y códigos de descuento. 

CentralCambioTurno: Verifica que una propuesta de horario sea válida y que la cobertura de empleados no quede por debajo de los mínimos. 

SolicitudCambioTurno: Representa la petición de cambio de turno de un empleado. Tiene fecha, turno solicitado y estado; se puede aprobar o rechazar. 

5. Equipos, jugadores y estadísticas 

5.1. Paquete equipos 

CentralEquipos: Mantiene el listado de equipos. Crea equipos, busca equipos existentes, inscribe o quita jugadores y controla la baja de equipos. 

Equipo: Guarda nombre, deporte, categoría, cupos y jugadores. Revisa si todavía hay cupos y si una camiseta está disponible; también conserva amonestaciones. 

5.2. Paquete jugadores 

CentralJugadores: Registra jugadores individuales y de conjunto. Verifica requisitos como categoría y nivel, busca jugadores y actualiza el ELO en partidos de práctica. 

Jugador: Clase común con identificador, usuario, estadísticas acumuladas, asistencias, suspensiones y amonestaciones. 

JugadorIndividual: Guarda disciplina, nivel y calificación ELO, incluido el historial. Sirve para disciplinas individuales y comprobar niveles compatibles. 

JugadorConjunto: Guarda la posición, número de camiseta, deporte y el equipo al que pertenece un jugador de conjunto. 

5.3. Paquete estadisticas 

En este paquete las estadísticas cambian según el deporte. La clase Estadistica tiene lo compartido y las otras clases guardan los valores propios de cada disciplina. El método getValorPrincipal() se usa, entre otras cosas, para calcular la gráfica de rendimiento. 

Estadistica: Base de las estadísticas. Guarda la identificación del jugador, permite crear el tipo de estadística según el deporte y define las operaciones de sumar y obtener el valor principal. 

EstadisticaFutbol: Trabaja con goles y asistencias. 

EstadisticaBasket: Trabaja con puntos y rebotes. 

EstadisticaVolley: Trabaja con aces y bloqueos. 

EstadisticaTenisPadel: Trabaja con sets, games, aces y errores no forzados. 

EstadisticaTenisMesa: Trabaja con sets ganados y puntos totales. 

6. Instalaciones, reservas y entrenamientos 

6.1. Paquete instalaciones 

CentralInstalaciones: Guarda las instalaciones, las crea o elimina, cambia sus horarios y revisa el máximo de instalaciones simultáneas de cada tipo. 

Instalacion: Representa una cancha o espacio del club. Tiene tipo, capacidad, si es techada y los horarios de atención y disponibilidad. Comprueba si está libre en una fecha y unas horas. 

6.2. Paquete reservas 

CentralReservas: Crea, cancela, busca y consulta reservas por fecha. También identifica reservas futuras o fuera de horario y ayuda a liberar espacios. 

Reserva: Guarda identificador, instalación, fecha, horas y usuario que reservó. Puede revisar cruces de horarios, si está en curso y si es futura. 

6.3. Paquete entrenamientos 

CentralSesionesEntrenamiento: Crea sesiones de equipo o de raqueta, busca sesiones, registra asistencia y evaluación y puede cancelar una sesión ligada a una reserva. 

SesionEntrenamiento: Clase base con fecha, hora, duración, entrenador, reserva y asistencias. Incluye métodos para conocer los convocados y consultar el resumen. 

SesionEntrenamientoConjunto: Representa entrenamientos convocados para un equipo completo y guarda su identificador. 

SesionEntrenamientoIndividual: Representa entrenamientos con una lista específica de jugadores convocados. 

AsistenciaJugador: Guarda el jugador, el estado de asistencia, una evaluación y un comentario. El código reconoce estados como asistió, llegó tarde y faltó. 

7. Partidos, competencias y amonestaciones 

7.1. Paquete partidos 

Partidos: Es la clase que coordina los diferentes partidos. Programa partidos internos, de competencia y de práctica, busca partidos, registra marcadores, verifica jugadores habilitados y maneja suspensiones. 

Partido: Clase base con identificador, fecha, deporte, categoría, estado, estadísticas y amonestaciones. Las subclases agregan la información de cada tipo de partido. 

PartidoInterno: Partido entre dos equipos del club. Guarda marcadores y los jugadores habilitados de cada lado. 

PartidoCompetencia: Partido de una competencia. Guarda equipo propio, rival, escenario, marcadores y participantes habilitados. 

PartidoPractica: Partido reservado por un socio. Tiene modalidad, disciplina, jugadores y reserva asociada; puede registrar el resultado. 

PartidoTorneo: Partido correspondiente a un torneo interno. Guarda los dos participantes, el marcador y permite obtener el ganador. 

7.2. Paquete competencia 

CentralCompetencias: Crea competencias, inscribe equipos, registra partidos, consulta posiciones, goleadores y jugador destacado, y cierra competencias. 

Competencia: Guarda datos comunes como nombre, temporada, deporte, categoría y formato. Tiene reglas de inscripción, partidos, puntuaciones, posiciones y estadísticas. 

CompetenciaASCUN: Competencia que puede manejar fase de grupos y eliminación directa. Permite crear grupos y pasar de fase. 

CompetenciaCerros: Otra modalidad de competencia, con su propia forma de consultar la tabla de posiciones. 

EquipoCompetencia: Base para equipos que participan en una competencia; guarda su identificador y puntos. 

EquipoPropioCompetencia: Relaciona un equipo real del club con su nómina inscrita y sus amonestaciones. 

EquipoAfueraCompetencia: Representa un equipo externo y guarda algunos datos resumidos, como inscritos, habilitados y jugador destacado. 

FaseGrupos: Crea grupos, distribuye equipos y consulta los clasificados. 

FaseEliminacionDirecta: Mantiene los equipos que siguen y los que quedan eliminados en la fase de eliminación. 

Grupo: Guarda el nombre y los equipos que pertenecen a un grupo. 

7.3. Paquete amonestaciones 

Amonestacion: Clase base con la descripción y el jugador relacionado. Define la verificación de suspensiones. 

AmonestacionFutbol: Guarda tarjetas amarillas y rojas y determina si se genera una suspensión según las reglas. 

8. Torneos y premios 

8.1. Paquete torneos 

El sistema de torneos fue incorporado en la segunda entrega. CentralTorneos es quien coordina inscripciones y estados; la clase Torneo guarda lo que todos los torneos tienen en común. Hay torneos recreativos y competitivos, con formas diferentes de entregar premios. 

CentralTorneos: Administra los torneos. Permite crearlos, buscarlos, inscribir y retirar participantes, revisar cupos y niveles, iniciar y finalizar torneos, registrar partidos y entregar premios y bonos. 

Torneo: Base con nombre, deporte, modalidad, categoría, fecha, cupos, estado, inscripciones, partidos y premios. Revisa que las operaciones se hagan en el estado apropiado. 

TorneoRecreativo: Torneo que no cobra inscripción y puede entregar bonos de descuento a los ganadores. 

TorneoCompetitivo: Torneo con tarifa y recaudo. Calcula los premios en efectivo siguiendo las reglas del proyecto. 

ParticipanteTorneo: Base común para participantes individuales, parejas y equipos. Permite consultar quiénes integran una inscripción. 

ParticipanteIndividual: Representa a una persona que participa sola, junto con su nivel y si es empleado. 

ParejaTorneo: Representa dos participantes inscritos como pareja y su nivel. 

EquipoTorneo: Representa a un equipo del club que compite en conjunto y sus integrantes. 

InscripcionTorneo: Une un participante con el torneo e indica el tipo de cupo, la tarifa pagada y la fecha de inscripción. 

8.2. Paquete premios 

Premio: Base de los premios. Guarda identificador, torneo de origen, posición, beneficiario y fecha. 

BonoDescuento: Premio con porcentaje, estado y titular. Puede calcular un descuento y marcarse como usado. 

PremioEfectivo: Premio que representa dinero en efectivo y conserva su valor. 

9. Tienda, cafetería y ventas 

Este paquete contiene la parte comercial del club. Separar artículos, ventas y establecimientos ayuda a que cada clase tenga una tarea clara. Las ventas se usan luego para los reportes y para la gráfica de compras. 

Articulo: Base de los productos con nombre, precio y cantidades disponibles por ubicación. Permite abastecer, mover unidades y descontar inventario. 

ArticuloTienda: Producto de la tienda deportiva, con una categoría propia. 

ArticuloCafeteria: Base de productos de cafetería. Permite consultar si es caliente y si tiene alérgenos. 

Bebida: Artículo de cafetería que registra si la bebida es caliente. 

Snack: Artículo de cafetería que registra los alérgenos. 

Tienda: Mantiene inventario, ventas, sugerencias y códigos de descuento de la tienda. Permite registrar compras y consultar ventas por fechas. 

Cafeteria: Maneja inventario, ventas y sugerencias de cafetería. Calcula impuestos y propina sugerida; también permite consultar alérgenos. 

Venta: Base con datos generales de una transacción: comprador, fecha, valor, descuento, impuestos y puntos redimidos. Calcula valores totales y puntos. 

VentaTienda: Venta específica de la tienda, con artículos y cantidades; considera descuentos por código o bonos según la operación. 

VentaCafeteria: Venta específica de cafetería, con artículos, cantidades y propina. 

PagoMensualidad: Registro de un pago mensual del club. Se usa en los reportes administrativos. 

10. Interfaz gráfica 

La interfaz se hizo con Swing. Las clases de interfazgrafica reciben acciones, muestran formularios y presentan resultados. Se busca que la lógica de reglas del club permanezca principalmente en las clases del dominio y en los controladores, en lugar de quedar dentro de cada botón. 

10.1. Inicio de la aplicación y navegación 

CentralInterfazGrafica: Tiene el main general. Abre la aplicación en el hilo de eventos de Swing y construye el modelo y la ventana. 

VentanaPrincipal: Es la ventana JFrame. Muestra login y registro, crea el panel del rol luego de autenticar, controla el menú lateral y el contenido, y guarda al salir. 

PanelContenido: Usa CardLayout para cambiar de pantalla sin crear una ventana nueva cada vez. También incorpora desplazamiento. 

InterfazGraficaAdministrador: Punto de entrada que abre la aplicación únicamente para el rol administrador. 

InterfazGraficaSocio: Punto de entrada para socio. 

InterfazGraficaEmpleado: Punto de entrada para empleado. 

InterfazGraficaParticipante: Punto de entrada para participante. 

10.2. Acceso 

PanelLogin: Formulario de inicio de sesión; recoge usuario y contraseña y llama a la ventana para autenticarse. 

PanelCrearCuenta: Formulario para registrar estudiantes no socios o personas externas y regresar al login. 

10.3. Paneles según el rol 

PanelRol ofrece la estructura común del menú y las opciones. Las clases concretas arman las pantallas del tipo de usuario correspondiente. 

PanelRol: Base de los paneles de rol. Organiza opciones, pantalla inicial, navegación y cierre de sesión. 

PanelAdministrador: Agrupa el menú del administrador y crea pantallas como inventario, turnos, torneos, reportes y gráficas. 

PanelUsuario: Contiene opciones comunes de quienes pueden comprar o consultar información como usuarios. 

PanelSocio: Agrega opciones de reservas y actividades de socio. 

PanelEmpleado: Agrega opciones de turnos, códigos de descuento y sugerencias. 

PanelEntrenador: Agrega opciones para crear sesiones y registrar asistencia y evaluación. 

PanelParticipante: Ofrece consulta, inscripción y retiro de torneos para participantes. 

10.4. Pantallas de operaciones comunes 

Pantalla: Clase base de pantallas. Ayuda a crear formularios, leer campos, convertir números y fechas y mostrar resultados o avisos. 

PantallaComprasUsuario: Formularios para comprar, cotizar cafetería, consultar alérgenos, consumir bebidas y revisar puntos o bonos. 

PantallaOpcionesEmpleado: Formularios para compartir descuentos, pedir cambio de turno y sugerir artículos. 

PantallaReservasSocio: Formularios para consultar disponibilidad, reservar, cancelar y registrar resultados de práctica. 

PantallaSesionesEntrenador: Formularios de creación de sesiones, asistencia y evaluación. 

PantallaTorneosParticipante: Permite consultar torneos y sus detalles, inscribirse y retirarse. 

10.5. Pantallas administrativas 

PantallaAdministrador: Base para las diferentes secciones del administrador. Maneja la presentación de opciones de cada sección. 

PantallaEquiposJugadores: Registro de usuarios, creación y eliminación de equipos y jugadores. 

PantallaInstalaciones: Administración de instalaciones, límites simultáneos y cambios de horario. 

PantallaInventario: Consulta y gestión del inventario, movimientos y abastecimiento. 

PantallaPartidosCompetencias: Administración de partidos y competencias, marcadores, estadísticas y amonestaciones. 

PantallaReportes: Generación de reportes, consulta de historial, pagos mensuales y acceso a las gráficas. 

PantallaSugerencias: Revisión y resolución de sugerencias de productos. 

PantallaTorneosAdministrador: Creación y gestión de torneos, estados, partidos y posiciones. 

PantallaTurnos: Asignación de turnos y resolución de solicitudes de cambio. 

PantallaGraficas: Muestra cuatro pestañas con sus filtros. Pide los datos al ControladorGraficas y actualiza la gráfica correspondiente. 

10.6. Componentes gráficos reutilizables 

Estas clases se usan para evitar repetir el mismo estilo y los mismos formularios en muchas pantallas. Algunas también dibujan bordes, fondos o iconos con Graphics. 

Colores: Reúne los colores usados en las ventanas. 

Fuentes: Reúne fuentes y tamaños de texto. 

BarraSuperior: Muestra la franja superior de la ventana y el usuario que ha ingresado. 

BarraLateral: Menú lateral con opciones del rol y botón de cerrar sesión. Marca la opción seleccionada. 

BotonRedondeado: Botón base con dibujo y bordes redondeados. 

BotonPrincipal: Variante del botón para acciones principales. 

BotonSecundario: Variante para acciones secundarias. 

BotonDestructivo: Variante para acciones delicadas o de eliminación. 

CampoTexto: Componente de texto con estilo propio y utilidad para revisar si está vacío. 

CampoSeleccion: Selector de opciones con método para obtener lo escogido. 

GrupoRadio: Conjunto de opciones excluyentes, del cual se obtiene la selección. 

SelectorHoras: Componente para seleccionar horas de un horario. 

Tarjeta: Contenedor visual con un estilo común para agrupar información. 

TarjetaOpcion: Tarjeta que representa una acción del menú y responde al clic. 

TarjetaResumen: Tarjeta para organizar filas de texto y estados. 

CajaAviso: Recuadro para mostrar un mensaje importante. 

TablaSimple: Tabla para presentar datos y obtener la fila seleccionada. 

DialogoError: Ventana de diálogo usada para informar errores al usuario. 

DialogoExito: Ventana de diálogo usada para confirmar acciones realizadas. 

EstadoVacio: Mensaje que se presenta cuando una consulta no devuelve elementos. 

11. Cómo funcionan las cuatro gráficas 

Las cuatro gráficas pertenecen a la interfaz del administrador. PantallaGraficas reúne las pestañas, recibe los filtros y llama a ControladorGraficas. Después entrega los resultados a los paneles de dibujo, que usan JFreeChart. 

11.1. Clases de las gráficas 

EstiloGraficas: Aplica el aspecto común de las gráficas: fondo, colores, fuentes y detalles de dibujo. 

PanelGraficaPastel: Muestra victorias, derrotas y empates de un equipo en una gráfica de pastel. 

PanelGraficaBarras: Muestra el rendimiento acumulado de los jugadores con barras. 

PanelGraficaLineas: Muestra los porcentajes semanales de asistencia en una gráfica de líneas. 

PanelGraficaHistograma: Muestra la distribución de los valores de compra mediante intervalos en un histograma. 

PruebaGraficas: Clase con main que sirve para revisar visualmente algunas gráficas sin recorrer el programa completo. 

PanelGrafica: En el ZIP esta clase está vacía. No se debe confundir con los otros paneles, que sí contienen la implementación de las gráficas. 

11.2. De dónde salen los datos 

Resultados deportivos: filtrarCompe() busca partidos de competencia cerrados que coincidan con equipo, temporada y competencia. Compara los dos marcadores y cuenta victorias, derrotas y empates. Ese arreglo de tres números pasa a PanelGraficaPastel. 

Rendimiento: calcularRendimiento() recorre estadísticas registradas en partidos cerrados, revisa jugadores habilitados y acumula el valor principal de cada estadística por jugador. Ese mapa pasa a PanelGraficaBarras. 

Asistencia: calcularAsistencia() busca entrenamientos de conjunto del equipo entre las fechas seleccionadas. Agrupa por semana tomando el lunes como referencia y calcula los registros distintos de “faltó” sobre el total de registros de asistencia. Los porcentajes pasan a PanelGraficaLineas. Importante: el cálculo usa registros existentes; no cuenta automáticamente a todos los convocados. 

Compras: calcularHistograma() consulta las ventas de Tienda y/o Cafeteria entre dos fechas y utiliza calcularTotal() para formar un arreglo de valores. PanelGraficaHistograma los agrupa en cinco intervalos. Si todas las compras tienen el mismo valor, prepara un intervalo alrededor de ese valor para que la gráfica pueda dibujarse. 

Los filtros son equipo, temporada y competencia en las primeras dos gráficas; equipo y rango de fechas en asistencia; y establecimiento y rango de fechas en compras. Cuando faltan datos o el filtro no es válido, la pantalla muestra un aviso. 

12. Persistencia de datos 

Persistencia significa que al cerrar la aplicación no se pierda lo registrado. En este proyecto se usa JSON, y cada clase del paquete persistencia se encarga de una parte de los datos. Los objetos se relacionan normalmente por sus identificadores al guardarse. 

CentralPersistencia: Coordina el guardado y la carga. Tiene una lista ordenada de clases de persistencia y recorre esa lista para procesar los archivos. 

Persistencia: Clase base que contiene métodos para leer y escribir JSON y convertir fechas, arreglos, enteros y horarios. 

PersistenciaUsuarios: Guarda y recupera usuarios y solicitudes de cambio de turno. 

PersistenciaTiendas: Guarda inventarios, artículos, ventas y datos de tienda y cafetería. 

PersistenciaInstalaciones: Guarda instalaciones y horarios. 

PersistenciaReservas: Guarda reservas y sus referencias a instalaciones. 

PersistenciaJugadores: Guarda jugadores y las estadísticas que les corresponden. 

PersistenciaEquipos: Guarda equipos y referencias de sus integrantes. 

PersistenciaCompetencias: Guarda competencias, equipos participantes, grupos y fases. 

PersistenciaPartidos: Guarda los partidos, marcadores, estadísticas y amonestaciones. 

PersistenciaEntrenamientos: Guarda sesiones y registros de asistencia. 

PersistenciaClub: Guarda horario general y pagos de mensualidades. 

PersistenciaTorneos: Guarda torneos con participantes, inscripciones, partidos, premios y bonos. 

En CentralPersistencia la carga se ejecuta en este orden: usuarios, tiendas, instalaciones, reservas, jugadores, equipos, competencias, partidos, entrenamientos, club y torneos. El orden importa porque unos objetos necesitan consultar otros que ya fueron cargados. 

Los archivos de la carpeta datos son: usuarios.json, tiendas.json, instalaciones.json, reservas.json, jugadores.json, equipos.json, competencias.json, partidos.json, entrenamientos.json, club.json y torneos.json. Si se modifica la forma en que se guarda una clase, normalmente hay que revisar también la clase de persistencia correspondiente. 

13. Excepciones 

El paquete excepciones contiene una jerarquía de errores específicos del club. ClubSenecaException es la base de esa jerarquía y otras clases representan los casos que pueden salir mal. Muchas son clases cortas que reciben un mensaje en el constructor. La interfaz captura estos errores y muestra el mensaje con DialogoError. 

Acceso, usuarios y acciones 

Son errores de autenticación, operaciones no permitidas, datos inválidos, duplicados o elementos que no se encontraron. 

Clases: ClubSenecaException, AccionNoPermitidaException, AutenticacionException, CredencialesInvalidasException, ElementoDuplicadoException, ElementoNoEncontradoException, ValorInvalidoException. 

Turnos, sesiones y asistencias 

Aparecen cuando no se respetan horarios, convocatorias, estados de asistencia o reglas de evaluación. 

Clases: CoberturaTurnosException, TurnoException, FueraDeTurnoException, EntrenamientoException, EstadoAsistenciaInvalidoException, EvaluacionInvalidaException, JugadorNoConvocadoException, SesionIncompletaException. 

Equipos, jugadores, partidos y competencias 

Agrupan las validaciones deportivas: cupos y camisetas, compatibilidad de equipos, habilitación de jugadores, marcadores y requisitos de competencias. 

Clases: EquipoException, EquipoPorDeporteException, CupoEquipoExcedidoException, CamisetaRepetidaException, CategoriaEdadException, NivelIncompatibleException, EquiposIncompatiblesException, JugadorNoInscritoException, JugadorSuspendidoException, MinimoJugadoresException, PartidoException, MarcadorInvalidoException, CompetenciaException, RequisitosInscripcionException. 

Instalaciones y reservas 

Se usan para avisar si una instalación está ocupada, tiene reservas, no tiene capacidad o supera los límites permitidos. 

Clases: InstalacionException, InstalacionConReservasException, InstalacionNoDisponibleException, CapacidadInstalacionException, MaximoSimultaneasException. 

Compras, premios y torneos 

Se relacionan con existencias, descuentos, puntos, bonos, estados de torneos, inscripciones y cupos agotados. 

Clases: TiendaException, BebidaCalienteException, CodigoDescuentoInvalidoException, InventarioInsuficienteException, PromocionNoAcumulableException, PuntosInsuficientesException, BonoNoDisponibleException, TorneoException, EstadoTorneoException, InscripcionTorneoException, CuposAgotadosException. 

Archivos 

Reporta problemas al leer o guardar la información del sistema. 

Clases: PersistenciaException. 

14. Pruebas del proyecto 

La carpeta test tiene pruebas con JUnit. Las pruebas de clases revisan operaciones concretas, mientras que las de integración ponen a trabajar varias partes del club. Las clases listadas a continuación son los archivos de prueba que aparecen en esta entrega. 

CentralUsuariosTest: Pruebas relacionadas con usuarios y sus operaciones. 

CentralJugadoresTest: Pruebas de registro y administración de jugadores. 

JugadorIndividualTest: Pruebas de propiedades y reglas del jugador individual. 

CompetenciaASCUNTest: Pruebas del funcionamiento de la competencia ASCUN. 

CentralSesionesEntrenamientoTest: Pruebas de sesiones y sus operaciones. 

EstadisticaTest: Pruebas relacionadas con estadísticas deportivas. 

InstalacionTest: Pruebas de instalaciones y disponibilidad. 

PartidosTest: Pruebas relacionadas con partidos. 

CentralPersistenciaTest: Pruebas del guardado y la carga de información. 

CentralReservasTest: Pruebas de creación y administración de reservas. 

ArticuloTest: Pruebas de productos e inventario. 

CafeteriaTest: Pruebas de la cafetería. 

TiendaTest: Pruebas de la tienda. 

CentralTorneosTest: Pruebas de las reglas y operaciones de torneos. 

Club: Clase de apoyo usada por las pruebas de integración. 

RFAdministradorTest: Pruebas que recorren funciones del administrador. 

RFEmpleadosTest: Pruebas que recorren funciones de empleados. 

RFSocioTest: Pruebas que recorren funciones del socio. 

RFTorneosTest: Pruebas de integración del sistema de torneos. 

Las clases de pruebas describen una cobertura disponible, pero no estamos afirmando aquí que todas pasen en cualquier computador. Para comprobarlo se deben ejecutar usando el JAR de JUnit incluido en lib y revisar el resultado. 

15. Ejemplos de recorridos del código 

15.1. Iniciar sesión 

1. PanelLogin lee usuario y contraseña. 2. VentanaPrincipal.iniciarSesion() llama a CentralClubSeneca.iniciarSesion(). 3. CentralUsuarios.autenticar() revisa las credenciales. 4. CentralClubSeneca crea el ControladorRol que corresponde. 5. VentanaPrincipal crea un PanelRol y muestra el menú del usuario. Si hay un problema con las credenciales, se muestra un diálogo de error. 

15.2. Registrar una compra 

1. PantallaComprasUsuario recoge artículos, cantidades y descuentos. 2. ControladorUsuario.comprar() aplica las reglas del usuario y consulta los establecimientos. 3. Tienda.registrarVenta() o Cafeteria.registrarVenta() revisa existencias, crea la venta y ajusta inventario. 4. Se calculan totales y puntos y la pantalla muestra el resultado. 

15.3. Inscribirse a un torneo 

1. PantallaTorneosParticipante recibe el torneo y los datos del participante. 2. ControladorParticipante llama a CentralTorneos. 3. CentralTorneos revisa estado, cupos, nivel y demás reglas. 4. Se crea una InscripcionTorneo si se cumplen las condiciones. 5. La pantalla muestra el resultado o la excepción con el motivo del rechazo. 

15.4. Reservar una instalación 

1. PantallaReservasSocio pide instalación, fecha y horario. 2. ControladorSocio consulta CentralInstalaciones y CentralReservas. 3. Se comprueba disponibilidad, horas y condiciones de la reserva. 4. Si todo es válido se registra una Reserva, y la instalación refleja la ocupación. 

15.5. Registrar asistencia 

1. PantallaSesionesEntrenador llama a ControladorEntrenador. 2. El controlador comprueba que la sesión corresponda al entrenador. 3. CentralSesionesEntrenamiento y SesionEntrenamiento registran una AsistenciaJugador. 4. La información queda disponible para consultas y para la gráfica de asistencia. 

15.6. Consultar una gráfica 

1. El administrador entra en Reportes y abre la sección de gráficas. 2. PantallaGraficas recibe los filtros. 3. ControladorGraficas consulta competencias, sesiones o ventas. 4. Devuelve datos simples, como arreglos o mapas. 5. El panel de la gráfica actualiza lo que se ve en pantalla. 

15.7. Guardar la información 

1. Al cerrar sesión o salir, el programa llama a guardarInformacion(). 2. CentralClubSeneca delega en CentralPersistencia. 3. CentralPersistencia recorre sus clases de persistencia. 4. Cada una convierte sus objetos a JSON y escribe el archivo dentro de datos. 

 
