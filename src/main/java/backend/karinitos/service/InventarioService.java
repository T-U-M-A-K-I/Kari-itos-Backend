package backend.karinitos.service;

import backend.karinitos.dto.inventario.InventarioDTO;
import backend.karinitos.dto.inventario.InventarioDTO.*;
import backend.karinitos.dto.productos.PaginaDTO;

import java.util.List;

public interface InventarioService {

    PaginaDTO<InventarioDTO> listar(String estado, int pagina, int tamano);

    InventarioDTO saldo(Long id);

    List<InventarioDTO> producto(Long id);

    Resultado registrar(String ruta, Operacion dto, String usuario);

    PaginaDTO<Movimiento> historial(Long id, Long usuario, int pagina, int tamano);

    Reserva reservar(Solicitud dto, String usuario);

    Reserva reserva(Long id);

    PaginaDTO<Reserva> reservas(boolean activas, int pagina, int tamano);

    Reserva cerrar(Long id, boolean entregar, String usuario);

    void expirar(Long id);
}
