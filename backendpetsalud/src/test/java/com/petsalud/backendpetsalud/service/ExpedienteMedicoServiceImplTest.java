package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoServiceImplTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteMedicoService;

    @Test
    void listarTodosLosRegistros_retornaLosRegistrosDelRepositorio() {
        List<ExpedienteMedico> registros = List.of(new ExpedienteMedico());
        when(expedienteMedicoRepository.findAll()).thenReturn(registros);

        List<ExpedienteMedico> resultado = expedienteMedicoService.listarTodosLosRegistros();

        assertSame(registros, resultado);
        verify(expedienteMedicoRepository).findAll();
    }
}
