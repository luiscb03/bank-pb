package com.pb.account.application.command;

import java.time.LocalDate;

public record ReporteEstadoCuentaCommand(
        Long clienteId,
        LocalDate fechaInicio,
        LocalDate fechaFin) {
}
