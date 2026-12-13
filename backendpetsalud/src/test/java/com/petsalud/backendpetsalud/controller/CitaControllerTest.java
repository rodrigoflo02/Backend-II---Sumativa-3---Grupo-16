package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.service.CitaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CitaControllerTest {

    @Mock
    private CitaService citaService;

    @InjectMocks
    private CitaController citaController;

    @Test
    void obtenerCitaPorId_incluyeEnlacesARecursosRelacionados() {
        Cita cita = Cita.builder()
                .id(10L)
                .mascota(Mascota.builder().id(20L).build())
                .veterinario(Usuario.builder().id(30L).build())
                .build();
        when(citaService.obtenerCitaPorId(10L)).thenReturn(Optional.of(cita));

        ResponseEntity<EntityModel<Cita>> response = citaController.obtenerCitaPorId(10L);

        assertEquals("/api/citas/10", response.getBody().getRequiredLink("self").getHref());
        assertEquals("/api/mascotas/20", response.getBody().getRequiredLink("mascota").getHref());
        assertEquals("/api/expedientes/mascota/20",
                response.getBody().getRequiredLink("expedientes").getHref());
        assertEquals("/api/usuarios/30", response.getBody().getRequiredLink("veterinario").getHref());
    }
}
