package com.pb.account.application.result;

import java.time.LocalDate;
import java.util.List;

public record ReporteEstadoCuentaDTO(
        Long clienteId,
        String cliente,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<CuentaEstadoDTO> cuentas,
        List<MovimientoEstadoDTO> movimientos) {
}
