package backend.karinitos.service.impl;

import backend.karinitos.repository.InventarioRepository;
import backend.karinitos.service.InventarioService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class VencimientosReservas {

    private final InventarioRepository repo;
    private final InventarioService servicio;

    @Scheduled(
            fixedDelayString = "${app.reservas.intervalo-ms:60000}",
            initialDelayString = "${app.reservas.intervalo-ms:60000}"
    )
    public void revisar() {

        for (Long id : repo.vencidas()) {

            try {

                servicio.expirar(id);

            } catch (RuntimeException ex) {

                log.warn(
                        "Reserva {} pendiente de revisión ({})",
                        id,
                        ex.getClass().getSimpleName());
            }
        }
    }
}