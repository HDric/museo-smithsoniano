package com.museo.smithsonian.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;

import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.repository.UsuarioRepository;
import com.museo.smithsonian.service.ProductoService;
import com.museo.smithsonian.dto.ProductoDTO;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.validation.Valid;

@Controller
public class ProductoController {

    private final ProductoService productoService;
    private final UsuarioRepository usuarioRepository;

    public ProductoController(
            ProductoService productoService,
            UsuarioRepository usuarioRepository) {

        this.productoService = productoService;
        this.usuarioRepository = usuarioRepository;
    }

    // Mostrar productos activos
    @GetMapping("/empleado/productos")
    public String listarProductos(Model model) {

        model.addAttribute(
                "productos",
                productoService.listarProductosActivos()
        );
        model.addAttribute("productoDTO", new ProductoDTO());

        return "empleado/productos";
    }

    @PostMapping("/empleado/productos")
    public String registrarProducto(
            @Valid @ModelAttribute("productoDTO") ProductoDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Revise los datos del producto.");
            return "redirect:/empleado/productos";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());
        productoService.registrarProducto(producto, usuario, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("mensaje", "Producto registrado correctamente.");
        return "redirect:/empleado/productos";
    }

    @PostMapping("/empleado/productos/{id}/editar")
    public String actualizarProducto(
            @PathVariable Long id,
            @Valid @ModelAttribute("productoDTO") ProductoDTO dto,
            BindingResult result,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Revise los datos del producto.");
            return "redirect:/empleado/productos";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());
        productoService.actualizarProducto(id, producto, usuario, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("mensaje", "Producto actualizado correctamente.");
        return "redirect:/empleado/productos";
    }

    // Desactivar un producto
    @PostMapping("/empleado/productos/{id}/desactivar")
    public String desactivarProducto(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            productoService.desactivarProducto(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Producto desactivado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/productos";
    }

    // Activar un producto
    @PostMapping("/empleado/productos/{id}/activar")
    public String activarProducto(
            @PathVariable Long id,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        try {
            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            Usuario usuario = usuarioRepository.findByCorreo(auth.getName())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Usuario no encontrado."));

            productoService.activarProducto(
                    id,
                    usuario,
                    request.getRemoteAddr()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Producto activado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/empleado/productos";
    }
}
