package com.minimarket.service.impl;

import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Arroz Grado 1");
        producto.setPrecio(1500.0);
        producto.setStock(50);
    }

    @Test
    void testObtenerProductoPorId_Exitoso() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        Producto encontrado = productoService.findById(1L);
        assertNotNull(encontrado);
        assertEquals("Arroz Grado 1", encontrado.getNombre());
        assertEquals(50, encontrado.getStock());
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void testActualizarStock_Exitoso() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);


        producto.setStock(producto.getStock() - 10);

        Producto actualizado = productoService.save(producto);

        assertEquals(40, actualizado.getStock());
        verify(productoRepository, times(1)).save(producto);
    }
}