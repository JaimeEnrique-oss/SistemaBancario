package com.proyecto_final.dao;

import com.proyecto_final.models.*;
import com.proyecto_final.tools.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BancoDao {

    public Usuario loginUsuario(String correo, String password) throws SQLException {
        String sql = "SELECT ID_USUARIO, NOMBRE, APELLIDO, CORREO, TELEFONO, DIRECCION, FECHA_REGISTRO " +
                     "FROM USER WHERE UPPER(CORREO) = UPPER(?) AND CONTRASEÑA = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("FECHA_REGISTRO");
                    return new Usuario(
                            rs.getInt("ID_USUARIO"),
                            rs.getString("NOMBRE"),
                            rs.getString("APELLIDO"),
                            rs.getString("CORREO"),
                            rs.getString("TELEFONO"),
                            rs.getString("DIRECCION"),
                            ts != null ? ts.toLocalDateTime() : null
                    );
                }
            }
        }
        return null;
    }

    public Administrador loginAdministrador(String correo, String password) throws SQLException {
        String sql = "SELECT ID_ADMINISTRADOR, NOMBRE, APELLIDO, CORREO, TELEFONO, ESTADO " +
                     "FROM ADMINISTRATORS WHERE UPPER(CORREO) = UPPER(?) AND CONTRASEÑA = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Administrador(
                            rs.getInt("ID_ADMINISTRADOR"),
                            rs.getString("NOMBRE"),
                            rs.getString("APELLIDO"),
                            rs.getString("CORREO"),
                            rs.getString("TELEFONO"),
                            rs.getString("ESTADO")
                    );
                }
            }
        }
        return null;
    }

    public String registrarUsuarioConCuenta(String nombre, String apellido, String correo,
                                            String telefono, String password, String direccion,
                                            String tipoCuenta) throws SQLException {
        String insertUserSql = "INSERT INTO USER (NOMBRE, APELLIDO, CORREO, TELEFONO, CONTRASEÑA, DIRECCION, FECHA_REGISTRO) " +
                               "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        String insertAccountSql = "INSERT INTO ACCOUNTS (ID_USUARIO, NUMERO_CUENTA, TIPO_CUENTA, SALDO, FECHA_APERTURA, ESTADO) " +
                                  "VALUES (?, ?, ?, ?, NOW(), 'ACTIVA')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUsuario;
                try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    psUser.setString(1, nombre.trim());
                    psUser.setString(2, apellido.trim());
                    psUser.setString(3, correo.trim());
                    psUser.setString(4, telefono.trim());
                    psUser.setString(5, password);
                    psUser.setString(6, direccion.trim());
                    psUser.executeUpdate();

                    try (ResultSet keys = psUser.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se pudo obtener el ID del nuevo usuario.");
                        }
                        idUsuario = keys.getInt(1);
                    }
                }

                String numeroCuenta = generarNumeroCuentaUnico(conn);
                try (PreparedStatement psAcc = conn.prepareStatement(insertAccountSql)) {
                    psAcc.setInt(1, idUsuario);
                    psAcc.setString(2, numeroCuenta);
                    psAcc.setString(3, tipoCuenta);
                    psAcc.setBigDecimal(4, BigDecimal.ZERO);
                    psAcc.executeUpdate();
                }

                conn.commit();
                return numeroCuenta;
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException("Error al registrar usuario y cuenta: " + ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private String generarNumeroCuentaUnico(Connection conn) throws SQLException {
        Random rnd = new Random();
        String checkSql = "SELECT COUNT(*) FROM ACCOUNTS WHERE NUMERO_CUENTA = ?";
        for (int i = 0; i < 20; i++) {
            long num = 1000000000L + (Math.abs(rnd.nextLong()) % 9000000000L);
            String candidate = String.valueOf(num);
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        return candidate;
                    }
                }
            }
        }
        throw new SQLException("No se pudo generar un número de cuenta único.");
    }

    public Cuenta obtenerCuentaPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT ID_CUENTA, ID_USUARIO, NUMERO_CUENTA, TIPO_CUENTA, SALDO, FECHA_APERTURA, ESTADO " +
                     "FROM ACCOUNTS WHERE ID_USUARIO = ? ORDER BY ID_CUENTA ASC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("FECHA_APERTURA");
                    return new Cuenta(
                            rs.getInt("ID_CUENTA"),
                            rs.getInt("ID_USUARIO"),
                            rs.getString("NUMERO_CUENTA"),
                            rs.getString("TIPO_CUENTA"),
                            rs.getBigDecimal("SALDO"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("ESTADO")
                    );
                }
            }
        }
        return null;
    }

    public String generarCodigoParaUsuario(int idUsuario, String tipoCodigo) throws SQLException {
        String codigo = String.format("%06d", new Random().nextInt(1_000_000));
        String sql = "INSERT INTO CODE (ID_USUARIO, CODIGO, TIPO_CODIGO, FECHA_CREACION, FECHA_EXPIRACION, ESTADO) " +
                     "VALUES (?, ?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 10 MINUTE), 'ACTIVO')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, codigo);
            ps.setString(3, tipoCodigo);
            ps.executeUpdate();
        }
        return codigo;
    }

    public boolean validarYConsumirCodigo(int idUsuario, String codigoIngresado, String tipoCodigo) throws SQLException {
        String selectSql = "SELECT ID_CODIGO, FECHA_EXPIRACION, ESTADO FROM CODE " +
                           "WHERE ID_USUARIO = ? AND CODIGO = ? AND TIPO_CODIGO = ? ORDER BY ID_CODIGO DESC LIMIT 1";
        String updateSql = "UPDATE CODE SET ESTADO = 'USADO' WHERE ID_CODIGO = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psSel = conn.prepareStatement(selectSql)) {
                    psSel.setInt(1, idUsuario);
                    psSel.setString(2, codigoIngresado.trim());
                    psSel.setString(3, tipoCodigo);
                    try (ResultSet rs = psSel.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        String estado = rs.getString("ESTADO");
                        Timestamp exp = rs.getTimestamp("FECHA_EXPIRACION");
                        boolean vigente = exp == null || exp.toLocalDateTime().isAfter(LocalDateTime.now());
                        if (!"ACTIVO".equalsIgnoreCase(estado) || !vigente) {
                            conn.rollback();
                            return false;
                        }
                        int idCodigo = rs.getInt("ID_CODIGO");
                        try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                            psUpd.setInt(1, idCodigo);
                            psUpd.executeUpdate();
                        }
                    }
                }
                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException("Error al validar código: " + ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void realizarDeposito(int idUsuario, Integer idAdministrador, BigDecimal monto,
                                 String metodoPago, String referencia) throws SQLException {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("El monto del depósito debe ser mayor a cero.");
        }

        String updateSaldoSql = "UPDATE ACCOUNTS SET SALDO = SALDO + ? WHERE ID_USUARIO = ?";
        String insertDepSql = "INSERT INTO DEPOSITS (ID_USUARIO, ID_ADMINISTRADOR, MONTO, FECHA_DEPOSITO, METODO_PAGO, REFERENCIA, ESTADO) " +
                              "VALUES (?, ?, ?, NOW(), ?, ?, 'COMPLETADO')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psSaldo = conn.prepareStatement(updateSaldoSql)) {
                    psSaldo.setBigDecimal(1, monto);
                    psSaldo.setInt(2, idUsuario);
                    int filas = psSaldo.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("No se encontró una cuenta asociada al usuario.");
                    }
                }

                try (PreparedStatement psDep = conn.prepareStatement(insertDepSql)) {
                    psDep.setInt(1, idUsuario);
                    if (idAdministrador != null) {
                        psDep.setInt(2, idAdministrador);
                    } else {
                        psDep.setNull(2, Types.INTEGER);
                    }
                    psDep.setBigDecimal(3, monto);
                    psDep.setString(4, metodoPago);
                    psDep.setString(5, referencia);
                    psDep.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException("Error al realizar depósito: " + ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void realizarTransferencia(int idCuentaOrigen, String numeroCuentaDestino,
                                      BigDecimal monto, String concepto) throws SQLException {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("El monto de la transferencia debe ser mayor a cero.");
        }

        String selectOrigenSql = "SELECT ID_CUENTA, NUMERO_CUENTA, SALDO, ESTADO FROM ACCOUNTS WHERE ID_CUENTA = ?";
        String selectDestinoSql = "SELECT ID_CUENTA, NUMERO_CUENTA, ESTADO FROM ACCOUNTS WHERE NUMERO_CUENTA = ?";
        String debitarSql = "UPDATE ACCOUNTS SET SALDO = SALDO - ? WHERE ID_CUENTA = ?";
        String acreditarSql = "UPDATE ACCOUNTS SET SALDO = SALDO + ? WHERE ID_CUENTA = ?";
        String insertTransSql = "INSERT INTO TRANSFERS (ID_CUENTA_ORIGEN, ID_CUENTA_DESTINO, MONTO, FECHA_TRANSFERENCIA, CONCEPTO, ESTADO) " +
                                "VALUES (?, ?, ?, NOW(), ?, 'COMPLETADA')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idOrigen;
                BigDecimal saldoOrigen;
                String estadoOrigen;

                try (PreparedStatement psOrig = conn.prepareStatement(selectOrigenSql)) {
                    psOrig.setInt(1, idCuentaOrigen);
                    try (ResultSet rs = psOrig.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Cuenta de origen no encontrada.");
                        }
                        idOrigen = rs.getInt("ID_CUENTA");
                        saldoOrigen = rs.getBigDecimal("SALDO") != null ? rs.getBigDecimal("SALDO") : BigDecimal.ZERO;
                        estadoOrigen = rs.getString("ESTADO");
                    }
                }

                if (!"ACTIVA".equalsIgnoreCase(estadoOrigen)) {
                    throw new SQLException("La cuenta de origen no está activa.");
                }
                if (saldoOrigen.compareTo(monto) < 0) {
                    throw new SQLException("Saldo insuficiente para realizar la transferencia.");
                }

                int idDestino;
                String estadoDestino;
                try (PreparedStatement psDest = conn.prepareStatement(selectDestinoSql)) {
                    psDest.setString(1, numeroCuentaDestino.trim());
                    try (ResultSet rs = psDest.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("La cuenta destino no existe.");
                        }
                        idDestino = rs.getInt("ID_CUENTA");
                        estadoDestino = rs.getString("ESTADO");
                    }
                }

                if (idOrigen == idDestino) {
                    throw new SQLException("No puedes transferir a la misma cuenta de origen.");
                }
                if (!"ACTIVA".equalsIgnoreCase(estadoDestino)) {
                    throw new SQLException("La cuenta destino no está activa.");
                }

                try (PreparedStatement psDeb = conn.prepareStatement(debitarSql)) {
                    psDeb.setBigDecimal(1, monto);
                    psDeb.setInt(2, idOrigen);
                    psDeb.executeUpdate();
                }

                try (PreparedStatement psCred = conn.prepareStatement(acreditarSql)) {
                    psCred.setBigDecimal(1, monto);
                    psCred.setInt(2, idDestino);
                    psCred.executeUpdate();
                }

                try (PreparedStatement psTr = conn.prepareStatement(insertTransSql)) {
                    psTr.setInt(1, idOrigen);
                    psTr.setInt(2, idDestino);
                    psTr.setBigDecimal(3, monto);
                    psTr.setString(4, concepto != null && !concepto.isBlank() ? concepto.trim() : "TRANSFERENCIA JAVAFX");
                    psTr.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) throw sqlEx;
                throw new SQLException("Error al realizar transferencia: " + ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Deposito> obtenerDepositosPorUsuario(int idUsuario) throws SQLException {
        List<Deposito> lista = new ArrayList<>();
        String sql = "SELECT ID_DEPOSITO, ID_USUARIO, ID_ADMINISTRADOR, MONTO, FECHA_DEPOSITO, METODO_PAGO, REFERENCIA, ESTADO " +
                     "FROM DEPOSITS WHERE ID_USUARIO = ? ORDER BY FECHA_DEPOSITO DESC, ID_DEPOSITO DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("FECHA_DEPOSITO");
                    int admVal = rs.getInt("ID_ADMINISTRADOR");
                    Integer idAdm = rs.wasNull() ? null : admVal;
                    lista.add(new Deposito(
                            rs.getInt("ID_DEPOSITO"),
                            rs.getInt("ID_USUARIO"),
                            idAdm,
                            rs.getBigDecimal("MONTO"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("METODO_PAGO"),
                            rs.getString("REFERENCIA"),
                            rs.getString("ESTADO")
                    ));
                }
            }
        }
        return lista;
    }

    public List<Transferencia> obtenerTransferenciasPorCuenta(int idCuenta) throws SQLException {
        List<Transferencia> lista = new ArrayList<>();
        String sql = "SELECT t.ID_TRANSFERENCIA, t.ID_CUENTA_ORIGEN, t.ID_CUENTA_DESTINO, " +
                     "co.NUMERO_CUENTA AS CUENTA_ORIGEN_NUM, cd.NUMERO_CUENTA AS CUENTA_DESTINO_NUM, " +
                     "t.MONTO, t.FECHA_TRANSFERENCIA, t.CONCEPTO, t.ESTADO " +
                     "FROM TRANSFERS t " +
                     "JOIN ACCOUNTS co ON t.ID_CUENTA_ORIGEN = co.ID_CUENTA " +
                     "JOIN ACCOUNTS cd ON t.ID_CUENTA_DESTINO = cd.ID_CUENTA " +
                     "WHERE t.ID_CUENTA_ORIGEN = ? OR t.ID_CUENTA_DESTINO = ? " +
                     "ORDER BY t.FECHA_TRANSFERENCIA DESC, t.ID_TRANSFERENCIA DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            ps.setInt(2, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("FECHA_TRANSFERENCIA");
                    lista.add(new Transferencia(
                            rs.getInt("ID_TRANSFERENCIA"),
                            rs.getInt("ID_CUENTA_ORIGEN"),
                            rs.getInt("ID_CUENTA_DESTINO"),
                            rs.getString("CUENTA_ORIGEN_NUM"),
                            rs.getString("CUENTA_DESTINO_NUM"),
                            rs.getBigDecimal("MONTO"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("CONCEPTO"),
                            rs.getString("ESTADO")
                    ));
                }
            }
        }
        return lista;
    }

    public List<Usuario> listarUsuarios() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT ID_USUARIO, NOMBRE, APELLIDO, CORREO, TELEFONO, DIRECCION, FECHA_REGISTRO " +
                     "FROM USER ORDER BY ID_USUARIO DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("FECHA_REGISTRO");
                lista.add(new Usuario(
                        rs.getInt("ID_USUARIO"),
                        rs.getString("NOMBRE"),
                        rs.getString("APELLIDO"),
                        rs.getString("CORREO"),
                        rs.getString("TELEFONO"),
                        rs.getString("DIRECCION"),
                        ts != null ? ts.toLocalDateTime() : null
                ));
            }
        }
        return lista;
    }

    public List<Deposito> listarTodosDepositos() throws SQLException {
        List<Deposito> lista = new ArrayList<>();
        String sql = "SELECT ID_DEPOSITO, ID_USUARIO, ID_ADMINISTRADOR, MONTO, FECHA_DEPOSITO, METODO_PAGO, REFERENCIA, ESTADO " +
                     "FROM DEPOSITS ORDER BY FECHA_DEPOSITO DESC, ID_DEPOSITO DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("FECHA_DEPOSITO");
                int admVal = rs.getInt("ID_ADMINISTRADOR");
                Integer idAdm = rs.wasNull() ? null : admVal;
                lista.add(new Deposito(
                        rs.getInt("ID_DEPOSITO"),
                        rs.getInt("ID_USUARIO"),
                        idAdm,
                        rs.getBigDecimal("MONTO"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("METODO_PAGO"),
                        rs.getString("REFERENCIA"),
                        rs.getString("ESTADO")
                ));
            }
        }
        return lista;
    }
}
