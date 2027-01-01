package es.upm.etsisi.bd.logipack.dao;

import es.upm.etsisi.bd.logipack.modelo.Bulto;
import es.upm.etsisi.bd.logipack.modelo.CargaManifiesto;
import es.upm.etsisi.bd.logipack.modelo.Cliente;
import es.upm.etsisi.bd.logipack.modelo.EnvioCreado;
import es.upm.etsisi.bd.logipack.modelo.NuevoBulto;
import es.upm.etsisi.bd.logipack.modelo.OcupacionCentro;
import es.upm.etsisi.bd.logipack.modelo.ResumenFactura;
import es.upm.etsisi.bd.logipack.modelo.Transicion;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la base de datos de LogiPack Express mediante JDBC.
 *
 * <p>Toda la comunicación de la aplicación con MySQL pasa por esta clase: la interfaz gráfica solo llama
 * a sus métodos. Cada método recibe y devuelve objetos del paquete {@code modelo}, nunca objetos de JDBC.</p>
 *
 * <p>En cada hueco hay que escribir la sentencia SQL que se describe en el comentario del método y el código
 * JDBC que la ejecuta y convierte los resultados en objetos Java. Las sentencias usan:</p>
 * <ul>
 *   <li>las vistas del hito 3 ({@code v_cliente}, {@code v_estado_actual}, {@code v_historial},
 *       {@code v_ocupacion_centros}, {@code v_resumen_facturas} y {@code v_carga_manifiesto}), y</li>
 *   <li>las rutinas del hito 2 ({@code CalcularCostoEnvio}, {@code RegistrarTransitoPaquete},
 *       {@code GenerarFacturacionMensualEmpresa} y los disparadores).</li>
 * </ul>
 */
public class LogiPackDAO implements AutoCloseable {

    /** Estados posibles de un bulto, en el orden de la máquina de estados. */
    public static final List<String> ESTADOS = List.of(
            "Registrado", "En Almacén Origen", "En Tránsito", "En Centro Intermedio", "En Reparto",
            "Disponible en Taquilla", "Entregado", "Devuelto a Origen", "Incidencia");

    /** Prefijo de los códigos de seguimiento de los bultos nuevos. */
    public static final String PREFIJO_CODIGO = "LP-2026-";

    private final Connection conexion;

    public LogiPackDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public Connection getConexion() {
        return conexion;
    }

    @Override
    public void close() throws SQLException {
        conexion.close();
    }

    // =====================================================================
    // Clientes y destinos
    // =====================================================================

    /**
     * Devuelve todos los clientes (particulares y empresas) ordenados por nombre.
     *
     * <p>Usa la vista {@code v_cliente}.</p>
     */
    public List<Cliente> listarClientes() throws SQLException {
        // TODO Hueco 2: completar
        throw new UnsupportedOperationException("Hueco 2 sin completar");
    }

    /**
     * Devuelve las direcciones de todos los destinos (domicilios y puntos de recogida) ordenadas alfabéticamente.
     */
    public List<String> listarDestinos() throws SQLException {
        // TODO Hueco 3: completar
        throw new UnsupportedOperationException("Hueco 3 sin completar");
    }

    // =====================================================================
    // Seguimiento de bultos
    // =====================================================================

    /**
     * Busca un bulto por su código de seguimiento.
     *
     * <p>Los datos del bulto están en la tabla {@code bulto}; el NIF/CIF del cliente, en la tabla
     * {@code envio} del pedido al que pertenece; y el estado actual, en la vista {@code v_estado_actual}.
     * Un bulto sin ninguna transición debe encontrarse igualmente, con el estado actual a {@code null}.</p>
     *
     * @return el bulto, o {@link Optional#empty()} si no existe
     */
    public Optional<Bulto> buscarBulto(String codigo) throws SQLException {
        // TODO Hueco 4: completar
        throw new UnsupportedOperationException("Hueco 4 sin completar");
    }

    /**
     * Devuelve el historial de estados de un bulto ordenado cronológicamente (del más antiguo al más
     * reciente). Si el bulto no existe, devuelve una lista vacía.
     *
     * <p>Usa la vista {@code v_historial}.</p>
     */
    public List<Transicion> historial(String codigo) throws SQLException {
        // TODO Hueco 5: completar
        throw new UnsupportedOperationException("Hueco 5 sin completar");
    }

    /**
     * Registra un nuevo cambio de estado de un bulto llamando al procedimiento almacenado
     * {@code RegistrarTransitoPaquete} (hito 2, apartado «Procedimiento RegistrarTransitoPaquete»).
     * Los parámetros del método están en el mismo orden que los del procedimiento. Los parámetros opcionales que lleguen vacíos o a {@code null} se pasan al procedimiento como
     * {@code NULL} (usad {@link #setTextoONulo}).
     *
     * <p>La inserción que hace el procedimiento activa además los disparadores
     * {@code ControlIncidenciasReintentos} y {@code AuditCambiosEstadoPaquete} del hito 2.</p>
     *
     * @throws SQLException si el procedimiento rechaza el cambio (bulto inexistente, estado no válido,
     *                      bulto ya entregado...) o lo rechaza algún disparador
     */
    public void registrarTransicion(String codigo, String nuevoEstado, String codigoCentro, String matricula,
                                    String direccionDestino, String dniEmpleado, String observaciones)
            throws SQLException {
        // TODO Hueco 6: completar
        throw new UnsupportedOperationException("Hueco 6 sin completar");
    }

    // =====================================================================
    // Alta de envíos
    // =====================================================================

    /**
     * Calcula el importe del envío de un bulto con la función almacenada {@code CalcularCostoEnvio}
     * (hito 2, apartado «Función CalcularCostoEnvio»). Los parámetros se pasan en el orden de la función:
     * alto, ancho, largo, peso, urgente, seguro y valor declarado.
     */
    public BigDecimal calcularCoste(NuevoBulto bulto) throws SQLException {
        // TODO Hueco 7: completar
        throw new UnsupportedOperationException("Hueco 7 sin completar");
    }

    /**
     * Da de alta un envío nuevo de un cliente con todos sus bultos. Para cada bulto se registra además su
     * primera transición ({@code 'Registrado'}).
     *
     * <p>La operación es <b>atómica</b>: se hace en una única transacción, de modo que, si falla cualquiera
     * de las inserciones, se deshace todo y no queda ni el envío ni ninguno de sus bultos. Al terminar
     * (bien o mal) la conexión debe quedar con el modo {@code autoCommit} que tenía al principio.</p>
     *
     * <p>Pasos:</p>
     * <ol>
     *   <li>Obtener el número del nuevo pedido ({@code sqlNumPedido}) y el número del primer código de
     *       seguimiento libre ({@code sqlNumBulto}). Estas dos consultas ya están escritas: cada una devuelve
     *       una única fila con una única columna.</li>
     *   <li>Insertar el envío en {@code envio}, con la fecha de hoy ({@code CURDATE()}).</li>
     *   <li>Para cada bulto, generar su código con {@link #codigoSeguimiento(int)} (el primero con el número
     *       libre y los siguientes con los números consecutivos) e insertarlo en {@code bulto}. Su origen es
     *       la dirección del cliente (tabla {@code cliente}).</li>
     *   <li>Para cada bulto, insertar también en {@code transicion} su transición inicial: estado
     *       {@code 'Registrado'}, fecha y hora actuales ({@code NOW(3)}) y, como observaciones,
     *       {@code 'Alta registrada desde la aplicación de escritorio'}.</li>
     * </ol>
     *
     * <p>Cada inserción en {@code transicion} activa el disparador {@code AuditCambiosEstadoPaquete} del hito 2.</p>
     *
     * @return el número de pedido y los códigos de seguimiento asignados, en el orden de la lista
     * @throws SQLException si falla cualquier inserción (por ejemplo, si un destino no existe)
     */
    public EnvioCreado crearEnvio(String nifCliente, List<NuevoBulto> bultos) throws SQLException {
        if (bultos.isEmpty()) {
            throw new IllegalArgumentException("El envío debe tener al menos un bulto");
        }

        String sqlNumPedido = "SELECT COALESCE(MAX(num_pedido), 0) + 1 FROM envio";
        String sqlNumBulto = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo_seguimiento, 9) AS UNSIGNED)), 0) + 1 FROM bulto";

        // TODO Hueco 8: completar
        throw new UnsupportedOperationException("Hueco 8 sin completar");
    }

    // =====================================================================
    // Centros de distribución
    // =====================================================================

    /**
     * Devuelve la ocupación actual de todos los centros de distribución, de mayor a menor porcentaje de uso
     * y, a igual porcentaje, por código.
     *
     * <p>Usa la vista {@code v_ocupacion_centros}.</p>
     */
    public List<OcupacionCentro> ocupacionCentros() throws SQLException {
        // TODO Hueco 9: completar
        throw new UnsupportedOperationException("Hueco 9 sin completar");
    }

    // =====================================================================
    // Facturación
    // =====================================================================

    /**
     * Devuelve las facturas de una empresa ordenadas por número.
     *
     * <p>Usa la vista {@code v_resumen_facturas}.</p>
     */
    public List<ResumenFactura> facturasEmpresa(String nifEmpresa) throws SQLException {
        // TODO Hueco 10: completar
        throw new UnsupportedOperationException("Hueco 10 sin completar");
    }

    /**
     * Genera la factura de una empresa para un mes llamando al procedimiento almacenado
     * {@code GenerarFacturacionMensualEmpresa} (hito 2, apartado «Procedimiento
     * GenerarFacturacionMensualEmpresa»), que tiene un parámetro de salida con el número de la factura creada.
     *
     * @return el número de la factura creada, o {@code null} si la empresa no tenía nada que facturar
     */
    public Integer generarFactura(String nifEmpresa, int mes, int anio) throws SQLException {
        // TODO Hueco 11: completar
        throw new UnsupportedOperationException("Hueco 11 sin completar");
    }

    // =====================================================================
    // Manifiestos de carga
    // =====================================================================

    /**
     * Devuelve todos los manifiestos con su carga actual, del más reciente al más antiguo (por fecha y, en
     * la misma fecha, por identificador, ambos de mayor a menor).
     *
     * <p>Usa la vista {@code v_carga_manifiesto}.</p>
     */
    public List<CargaManifiesto> listarManifiestos() throws SQLException {
        // TODO Hueco 12: completar
        throw new UnsupportedOperationException("Hueco 12 sin completar");
    }

    /**
     * Añade varios bultos a un manifiesto de carga. El disparador {@code CheckCapacidadVehiculo} (hito 2,
     * apartado «Disparador CheckCapacidadVehiculo») comprueba cada inserción y la rechaza si se supera la
     * capacidad del vehículo.
     *
     * <p>La operación es <b>atómica</b>: o se cargan todos los bultos o no se carga ninguno. Al terminar
     * (bien o mal) la conexión debe quedar con el modo {@code autoCommit} que tenía al principio.</p>
     *
     * @throws SQLException si alguna inserción falla (bulto inexistente, bulto repetido, capacidad superada...)
     */
    public void cargarBultosEnManifiesto(int idManifiesto, List<String> codigos) throws SQLException {
        // TODO Hueco 13: completar
        throw new UnsupportedOperationException("Hueco 13 sin completar");
    }

    // =====================================================================
    // Utilidades
    // =====================================================================

    /**
     * Genera el código de seguimiento correspondiente a un número, por ejemplo {@code 16326 -> "LP-2026-16326"}.
     */
    public static String codigoSeguimiento(int numero) {
        return String.format("%s%05d", PREFIJO_CODIGO, numero);
    }

    /**
     * Asigna un parámetro de texto de una sentencia. Si el texto es {@code null} o está en blanco, asigna
     * {@code NULL}; en otro caso, asigna el texto sin espacios al principio ni al final.
     */
    public static void setTextoONulo(PreparedStatement ps, int posicion, String texto) throws SQLException {
        if (texto == null || texto.isBlank()) {
            ps.setNull(posicion, Types.VARCHAR);
        } else {
            ps.setString(posicion, texto.strip());
        }
    }
}
