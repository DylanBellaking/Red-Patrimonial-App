package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.SyncResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** CU-04: entrega en una sola llamada lo necesario para refrescar la base Room de la app. */
@Service
@RequiredArgsConstructor
public class SyncService {

    private final RecintoService recintoService;
    private final PublicacionService publicacionService;
    private final RutaService rutaService;

    @Transactional(readOnly = true)
    public SyncResponse sincronizar() {
        return new SyncResponse(
                recintoService.buscar(null, null, null),
                publicacionService.eventosProximos(null, null),
                publicacionService.avisosVigentes(),
                rutaService.oficiales(false),
                LocalDateTime.now());
    }
}
