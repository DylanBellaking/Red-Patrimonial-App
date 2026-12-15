package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.SyncResponse;
import cl.duoc.redpatrimonial.service.SyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;

    /** CU-04: sincronización completa para la base local Room. */
    @GetMapping("/api/sync")
    public SyncResponse sync() {
        return syncService.sincronizar();
    }
}
