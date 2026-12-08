package com.museo.smithsonian.controller;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.museo.smithsonian.entity.Bitacora;
import com.museo.smithsonian.service.BitacoraService;

@Controller
public class BitacoraController {

    private final BitacoraService bitacoraService;

    public BitacoraController(BitacoraService bitacoraService) {
        this.bitacoraService = bitacoraService;
    }

    // Mostrar todos los registros de la bitácora
    @GetMapping("/admin/bitacora")
    public String listarBitacora(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Page<Bitacora> registros = bitacoraService.listarRegistros(
                PageRequest.of(Math.max(page, 0), size));

        model.addAttribute("registros", registros);
        model.addAttribute("pagina", registros);

        return "admin/bitacora";
    }

    // Buscar registros por tipo de acción
    @GetMapping("/admin/bitacora/buscar")
    public String buscarPorAccion(
            @RequestParam(required = false) String accion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        if (accion == null || accion.trim().isEmpty()) {
            Page<Bitacora> registros = bitacoraService.listarRegistros(
                    PageRequest.of(Math.max(page, 0), size));
            model.addAttribute("registros", registros);
            model.addAttribute("pagina", registros);
        } else {
            Page<Bitacora> registros = bitacoraService.buscarPorAccion(
                    accion,
                    PageRequest.of(Math.max(page, 0), size));
            model.addAttribute("registros", registros);
            model.addAttribute("pagina", registros);
        }

        model.addAttribute("accion", accion);

        return "admin/bitacora";
    }

    @GetMapping("/admin/bitacora/exportar")
    public ResponseEntity<byte[]> exportar(
            @RequestParam(required = false) String accion) {

        List<Bitacora> registros = accion == null || accion.isBlank()
                ? bitacoraService.listarRegistros()
                : bitacoraService.buscarPorAccion(accion);

        StringBuilder csv = new StringBuilder(
                "ID,Usuario,Accion,Descripcion,Direccion IP,Fecha y hora\n");
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        for (Bitacora registro : registros) {
            csv.append(csv(registro.getId())).append(',')
                    .append(csv(registro.getUsuario() != null
                            ? registro.getUsuario().getCorreo() : "Sistema")).append(',')
                    .append(csv(registro.getAccion())).append(',')
                    .append(csv(registro.getDescripcion())).append(',')
                    .append(csv(registro.getIpCliente())).append(',')
                    .append(csv(registro.getFechaHora() != null
                            ? registro.getFechaHora().format(formato) : "-"))
                    .append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"bitacora.csv\"")
                .contentType(MediaType.parseMediaType(
                        "text/csv;charset=UTF-8"))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String csv(Object valor) {
        String texto = valor == null ? "" : valor.toString();
        return '"' + texto.replace("\"", "\"\"")
                .replace("\r", " ")
                .replace("\n", " ") + '"';
    }
}
