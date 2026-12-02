
package com.museo.smithsonian.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.museo.smithsonian.dto.CompraDTO;
import com.museo.smithsonian.dto.CompraDTO.ProductoCompraDTO;
import com.museo.smithsonian.entity.Compra;
import com.museo.smithsonian.entity.DetalleCompra;
import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.CompraService;
import com.museo.smithsonian.service.ProductoService;

@Controller
public class CompraController {

    private final CompraService compraService;
    private final UsuarioRepository usuarioRepository;
    private final ProductoService productoService;

    public CompraController(
            CompraService compraService,
            UsuarioRepository usuarioRepository,
            ProductoService productoService) {

        this.compraService = compraService;
        this.usuarioRepository = usuarioRepository;
        this.productoService = productoService;
    }

    // Obtener el usuario autenticado
    private Usuario obtenerUsuarioAutenticado() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {

            throw new IllegalArgumentException(
                    "No existe un usuario autenticado.");
        }

        return usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado."));
    }

    // Mostrar formulario de nueva compra
    @GetMapping("/cliente/compras/nueva")
    public String mostrarFormularioCompra(Model model) {

        List<Producto> productos =
                productoService.listarProductosActivos().stream()
                        .filter(producto -> producto.getStock() != null
                                && producto.getStock() > 0)
                        .toList();

        model.addAttribute("productos", productos);
        model.addAttribute("compraDTO", new CompraDTO());

        return "cliente/nueva-compra";
    }

    // Registrar una nueva compra
    @PostMapping("/cliente/compras")
    public String registrarCompra(
            @Valid @ModelAttribute("compraDTO") CompraDTO compraDTO,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Revisa las cantidades y selecciona al menos un producto."
            );

            return "redirect:/cliente/compras/nueva";
        }

        try {

            Usuario usuario = obtenerUsuarioAutenticado();

            List<DetalleCompra> detalles = new ArrayList<>();

            for (ProductoCompraDTO linea : compraDTO.getProductos()) {

                if (linea.getCantidad() == 0) {
                    continue;
                }

                Producto producto = new Producto();
                producto.setId(linea.getProductoId());

                DetalleCompra detalle = new DetalleCompra();
                detalle.setProducto(producto);
                detalle.setCantidad(linea.getCantidad());

                detalles.add(detalle);
            }

            Compra compra = compraService.registrarCompra(
                    usuario,
                    detalles,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Compra registrada correctamente. Número: "
                            + compra.getId()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/cliente/compras/nueva";
        }

        return "redirect:/cliente/compras";
    }

    // Consultar el historial de compras del cliente
    @GetMapping("/cliente/compras")
    public String historialCompras(Model model) {

        Usuario usuario = obtenerUsuarioAutenticado();

        model.addAttribute(
                "compras",
                compraService.listarComprasPorUsuario(usuario.getId())
        );

        return "cliente/compras";
    }

    // Consultar todas las compras (empleado)
    @GetMapping("/empleado/compras")
    public String listarCompras(Model model) {

        model.addAttribute(
                "compras",
                compraService.listarCompras()
        );

        return "empleado/compras";
    }

    // Consultar compras entre dos fechas
    @GetMapping("/empleado/compras/fechas")
    public String buscarComprasPorFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin,

            Model model) {

        if (inicio.isAfter(fin)) {

            model.addAttribute(
                    "error",
                    "La fecha inicial no puede ser posterior a la fecha final."
            );

            model.addAttribute(
                    "compras",
                    compraService.listarCompras()
            );

            model.addAttribute("inicio", inicio);
            model.addAttribute("fin", fin);

            return "empleado/compras";
        }

        model.addAttribute(
                "compras",
                compraService.listarComprasPorFechas(inicio, fin)
        );

        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);

        return "empleado/compras";
    }
}
