package com.capunay.almuerzoservice.service;

import com.capunay.almuerzoservice.dto.AlmuerzoRequest;
import com.capunay.almuerzoservice.dto.AlmuerzoResponse;
import com.capunay.almuerzoservice.dto.ResumenDiaResponse;
import com.capunay.almuerzoservice.entity.Almuerzo;
import com.capunay.almuerzoservice.entity.Usuario;
import com.capunay.almuerzoservice.repository.AlmuerzoRepository;
import com.capunay.almuerzoservice.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Servicio de negocio para gestionar pedidos de almuerzo aislados por usuario autenticado.
 */
@Service
public class AlmuerzoService {

    private final AlmuerzoRepository almuerzoRepository;
    private final UsuarioRepository usuarioRepository;

    public AlmuerzoService(AlmuerzoRepository almuerzoRepository, UsuarioRepository usuarioRepository) {
        this.almuerzoRepository = almuerzoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<AlmuerzoResponse> listarPorUsuario(String email) {
        Usuario usuario = obtenerUsuarioPorEmail(email);
        return almuerzoRepository.findByUsuarioIdOrderByIdDesc(usuario.getId())
                .stream()
                .map(AlmuerzoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AlmuerzoResponse obtenerPorId(Long id, String email) {
        Almuerzo almuerzo = buscarPedidoDelUsuario(id, email);
        return AlmuerzoResponse.fromEntity(almuerzo);
    }

    @Transactional
    public AlmuerzoResponse registrar(AlmuerzoRequest request, String email) {
        Usuario usuario = obtenerUsuarioPorEmail(email);

        Almuerzo almuerzo = new Almuerzo();
        almuerzo.setCliente(request.cliente().trim());
        almuerzo.setPlato(request.plato().trim());
        almuerzo.setCantidad(request.cantidad());
        almuerzo.setPrecio(request.precio());
        almuerzo.setFechaPedido(LocalDate.now());
        almuerzo.setEntregado(request.entregado() != null ? request.entregado() : false);
        almuerzo.setUsuario(usuario);

        Almuerzo guardado = almuerzoRepository.save(almuerzo);
        return AlmuerzoResponse.fromEntity(guardado);
    }

    @Transactional
    public AlmuerzoResponse actualizar(Long id, AlmuerzoRequest request, String email) {
        Almuerzo almuerzo = buscarPedidoDelUsuario(id, email);

        almuerzo.setCliente(request.cliente().trim());
        almuerzo.setPlato(request.plato().trim());
        almuerzo.setCantidad(request.cantidad());
        almuerzo.setPrecio(request.precio());
        if (request.entregado() != null) {
            almuerzo.setEntregado(request.entregado());
        }

        Almuerzo actualizado = almuerzoRepository.save(almuerzo);
        return AlmuerzoResponse.fromEntity(actualizado);
    }

    @Transactional
    public void eliminar(Long id, String email) {
        Almuerzo almuerzo = buscarPedidoDelUsuario(id, email);
        almuerzoRepository.delete(almuerzo);
    }

    @Transactional(readOnly = true)
    public ResumenDiaResponse resumenDelDia(String email) {
        Usuario usuario = obtenerUsuarioPorEmail(email);
        LocalDate hoy = LocalDate.now();
        List<Almuerzo> pedidosHoy = almuerzoRepository.findByUsuarioIdAndFechaPedido(usuario.getId(), hoy);

        int totalAlmuerzos = pedidosHoy.stream()
                .mapToInt(Almuerzo::getCantidad)
                .sum();

        BigDecimal montoTotal = pedidosHoy.stream()
                .map(Almuerzo::calcularTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ResumenDiaResponse(hoy, pedidosHoy.size(), totalAlmuerzos, montoTotal);
    }

    private Almuerzo buscarPedidoDelUsuario(Long id, String email) {
        Usuario usuario = obtenerUsuarioPorEmail(email);
        return almuerzoRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con id: " + id));
    }

    private Usuario obtenerUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + email));
    }
}
