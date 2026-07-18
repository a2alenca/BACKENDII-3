package com.minimarket.service.impl;

import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Venta venta;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        venta = new Venta();
        venta.setId(1L);
        venta.setFecha(new Date());
    }

    @Test
    void testRegistrarVenta_Exitoso() {
        when(ventaRepository.save(any(Venta.class))).thenReturn(venta);
        Venta ventaRegistrada = ventaService.save(venta);
        assertNotNull(ventaRegistrada);
        assertNotNull(ventaRegistrada.getFecha());
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }
}