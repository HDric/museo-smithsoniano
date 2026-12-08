package com.museo.smithsonian.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;

import com.museo.smithsonian.entity.Bitacora;
import com.museo.smithsonian.entity.Coleccion;
import com.museo.smithsonian.entity.Compra;
import com.museo.smithsonian.entity.DetalleCompra;
import com.museo.smithsonian.entity.Exposicion;
import com.museo.smithsonian.entity.Producto;
import com.museo.smithsonian.entity.Rol;
import com.museo.smithsonian.entity.SolicitudCliente;
import com.museo.smithsonian.entity.Usuario;
import com.museo.smithsonian.enums.RolNombre;
import com.museo.smithsonian.enums.EstadoCompra;
import com.museo.smithsonian.repository.BitacoraRepository;
import com.museo.smithsonian.repository.ColeccionRepository;
import com.museo.smithsonian.repository.CompraRepository;
import com.museo.smithsonian.repository.DetalleCompraRepository;
import com.museo.smithsonian.repository.ExposicionRepository;
import com.museo.smithsonian.repository.ProductoRepository;
import com.museo.smithsonian.repository.RolRepository;
import com.museo.smithsonian.repository.SolicitudClienteRepository;
import com.museo.smithsonian.repository.UsuarioRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ManagementFormsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    @Qualifier("inicializarRoles")
    private CommandLineRunner inicializador;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ColeccionRepository coleccionRepository;

    @Autowired
    private ExposicionRepository exposicionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BitacoraRepository bitacoraRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private DetalleCompraRepository detalleCompraRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private SolicitudClienteRepository solicitudClienteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void limpiarDatos() {
        detalleCompraRepository.deleteAll();
        compraRepository.deleteAll();
        bitacoraRepository.deleteAll();
        solicitudClienteRepository.deleteAll();
        usuarioRepository.deleteAll();
        productoRepository.deleteAll();
        coleccionRepository.deleteAll();
        exposicionRepository.deleteAll();
    }

    @Test
    void purchaseAndEditFormsRenderTheirExpectedPostRoutes() throws Exception {
        TestIds ids = guardarDatosDePrueba();

        mockMvc.perform(get("/cliente/compras/nueva"))
                .andExpect(status().isOk())
                .andExpect(view().name("cliente/nueva-compra"))
                .andExpect(content().string(containsString("action=\"/cliente/compras\"")))
                .andExpect(content().string(containsString("productos[0].productoId")))
                .andExpect(content().string(containsString("productos[0].cantidad")));

        mockMvc.perform(get("/empleado/productos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-bs-target=\"#productoModal\"")))
                .andExpect(content().string(containsString("action=\"/empleado/productos\"")))
                .andExpect(content().string(containsString(
                        "/empleado/productos/" + ids.productoId() + "/editar")));

        mockMvc.perform(get("/empleado/colecciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-bs-target=\"#coleccionModal\"")))
                .andExpect(content().string(containsString("action=\"/empleado/colecciones\"")))
                .andExpect(content().string(containsString(
                        "/empleado/colecciones/" + ids.coleccionId() + "/editar")));

        mockMvc.perform(get("/empleado/exposiciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-bs-target=\"#exposicionModal\"")))
                .andExpect(content().string(containsString("action=\"/empleado/exposiciones\"")))
                .andExpect(content().string(containsString(
                        "/empleado/exposiciones/" + ids.exposicionId() + "/editar")));

        mockMvc.perform(get("/admin/usuarios"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "/admin/usuarios/" + ids.usuarioId() + "/editar")));
    }

    @Test
    void loginPageSharesTheMuseumIdentityWithoutRepeatingTheLandingLayout() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(content().string(containsString("/css/home.css")))
                .andExpect(content().string(containsString("class=\"login-section\"")))
                .andExpect(content().string(containsString("Bienvenido")))
                .andExpect(content().string(not(containsString("class=\"artwork\""))))
                .andExpect(content().string(containsString("action=\"/login\"")));
    }

    @Test
    void successfulLoginChangesExistingSessionIdAndPreservesItsAttributes() throws Exception {
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE).orElseThrow();
        Usuario cliente = new Usuario();
        cliente.setNombres("Cliente");
        cliente.setApellidos("Prueba");
        cliente.setCorreo("cliente-login@example.test");
        cliente.setPassword(passwordEncoder.encode("Prueba1234"));
        cliente.setRol(rolCliente);
        cliente.setActivo(true);
        cliente.setBloqueado(false);
        usuarioRepository.saveAndFlush(cliente);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("preLoginMarker", "preserved");
        String originalSessionId = session.getId();

        try {
            mockMvc.perform(post("/login")
                            .session(session)
                            .param("correo", cliente.getCorreo())
                            .param("password", "Prueba1234"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cliente/inicio"));

            assertNotEquals(originalSessionId, session.getId());
            assertEquals("preserved", session.getAttribute("preLoginMarker"));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void customerRequestAcceptsAndPersists1000CharactersButRejects1001() throws Exception {
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE).orElseThrow();
        Usuario cliente = new Usuario();
        cliente.setNombres("Cliente");
        cliente.setApellidos("Prueba");
        cliente.setCorreo("cliente-solicitud@example.test");
        cliente.setPassword("not-used-by-this-test");
        cliente.setRol(rolCliente);
        cliente.setActivo(true);
        cliente.setBloqueado(false);
        usuarioRepository.saveAndFlush(cliente);
        autenticar(cliente.getCorreo(), "ROLE_CLIENTE");

        try {
            mockMvc.perform(post("/cliente/solicitudes/registrar")
                            .param("observaciones", "a".repeat(1000)))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cliente/solicitudes"));

            assertEquals(1, solicitudClienteRepository.count());
            assertEquals(1000, solicitudClienteRepository.findAll().get(0)
                    .getObservaciones().length());

            mockMvc.perform(post("/cliente/solicitudes/registrar")
                            .param("observaciones", "a".repeat(1001)))
                    .andExpect(status().isOk())
                    .andExpect(view().name("cliente/nueva-solicitud"));

            assertEquals(1, solicitudClienteRepository.count());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void registrationPageSharesTheMuseumVisualIdentity() throws Exception {
        mockMvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/registro"))
                .andExpect(content().string(containsString("/css/home.css")))
                .andExpect(content().string(containsString("class=\"register-shell\"")))
                .andExpect(content().string(containsString("action=\"/registro\"")))
                .andExpect(content().string(containsString("name=\"nombres\"")))
                .andExpect(content().string(containsString("name=\"apellidos\"")))
                .andExpect(content().string(not(containsString("class=\"artwork\""))));
    }

    @Test
    void clientPagesShareTheMuseumIdentityAndNavigation() throws Exception {
        guardarDatosDePrueba();
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE).orElseThrow();
        Usuario cliente = new Usuario();
        cliente.setNombres("Cliente");
        cliente.setApellidos("Prueba");
        cliente.setCorreo("cliente-forms@example.test");
        cliente.setPassword("not-used-by-this-test");
        cliente.setRol(rolCliente);
        cliente.setActivo(true);
        cliente.setBloqueado(false);
        usuarioRepository.saveAndFlush(cliente);
        autenticar(cliente.getCorreo(), "ROLE_CLIENTE");

        try {
            for (String ruta : List.of(
                    "/cliente/inicio",
                    "/cliente/compras",
                    "/cliente/compras/nueva",
                    "/cliente/solicitudes",
                    "/cliente/solicitudes/nueva",
                    "/cliente/cambiar-password")) {
                mockMvc.perform(get(ruta))
                        .andExpect(status().isOk())
                        .andExpect(content().string(containsString("/css/home.css")))
                        .andExpect(content().string(containsString("/css/client.css")))
                        .andExpect(content().string(containsString("home-navbar client-navbar")))
                        .andExpect(content().string(containsString("class=\"brand-mark\"")))
                        .andExpect(content().string(containsString("Cerrar sesión")))
                        .andExpect(content().string(not(containsString("class=\"artwork\""))));
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void authenticatedClientPageViewsAreAuditedWithRouteAndIp() throws Exception {
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE).orElseThrow();
        Usuario cliente = new Usuario();
        cliente.setNombres("Cliente");
        cliente.setApellidos("Auditoría");
        cliente.setCorreo("cliente-bitacora@example.test");
        cliente.setPassword("not-used-by-this-test");
        cliente.setRol(rolCliente);
        cliente.setActivo(true);
        cliente.setBloqueado(false);
        cliente = usuarioRepository.saveAndFlush(cliente);
        autenticar(cliente.getCorreo(), "ROLE_CLIENTE");

        try {
            mockMvc.perform(get("/cliente/inicio")
                            .with(request -> {
                                request.setRemoteAddr("203.0.113.42");
                                return request;
                            }))
                    .andExpect(status().isOk());
        } finally {
            SecurityContextHolder.clearContext();
        }

        List<Bitacora> registros = bitacoraRepository.findByUsuarioId(cliente.getId());
        assertEquals(1, registros.size());
        assertEquals("CONSULTA_PANTALLA", registros.get(0).getAccion());
        assertEquals("203.0.113.42", registros.get(0).getIpCliente());
        List<Bitacora> encontrados =
                bitacoraRepository
                        .findByAccionContainingIgnoreCaseOrDescripcionContainingIgnoreCaseOrderByFechaHoraDescIdDesc(
                                "/cliente/inicio", "/cliente/inicio");
        assertEquals(1, encontrados.size());
        assertEquals(registros.get(0).getId(), encontrados.get(0).getId());
    }

    @Test
    void auditPageRendersAssociatedUserWithoutLazyLoadingFailure() throws Exception {
        TestIds ids = guardarDatosDePrueba();
        Usuario admin = usuarioRepository.findById(ids.usuarioId()).orElseThrow();
        Bitacora registro = new Bitacora();
        registro.setAccion("PRUEBA_BITACORA");
        registro.setDescripcion("Registro para validar la vista");
        registro.setIpCliente("127.0.0.1");
        registro.setUsuario(admin);
        bitacoraRepository.saveAndFlush(registro);
        autenticar(admin.getCorreo(), "ROLE_ADMINISTRADOR");

        try {
            mockMvc.perform(get("/admin/bitacora"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("admin/bitacora"))
                    .andExpect(content().string(containsString(admin.getCorreo())))
                    .andExpect(content().string(containsString("PRUEBA_BITACORA")));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void adminRequestPagesRenderCustomerDetailsWithoutLazyLoadingFailure() throws Exception {
        TestIds ids = guardarDatosDePrueba();
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE).orElseThrow();
        Usuario cliente = new Usuario();
        cliente.setNombres("Cliente");
        cliente.setApellidos("Solicitud");
        cliente.setCorreo("cliente-solicitud-admin@example.test");
        cliente.setPassword("not-used-by-this-test");
        cliente.setRol(rolCliente);
        cliente.setActivo(true);
        cliente.setBloqueado(false);
        cliente = usuarioRepository.saveAndFlush(cliente);

        SolicitudCliente solicitud = new SolicitudCliente();
        solicitud.setUsuario(cliente);
        solicitud.setObservaciones("Solicitud de prueba para administración");
        solicitudClienteRepository.saveAndFlush(solicitud);
        Usuario admin = usuarioRepository.findById(ids.usuarioId()).orElseThrow();
        autenticar(admin.getCorreo(), "ROLE_ADMINISTRADOR");

        try {
            for (String ruta : List.of(
                    "/admin/solicitudes",
                    "/admin/solicitudes/pendientes")) {
                mockMvc.perform(get(ruta))
                        .andExpect(status().isOk())
                        .andExpect(view().name("admin/solicitudes"))
                        .andExpect(content().string(containsString("Cliente Solicitud")))
                        .andExpect(content().string(containsString(cliente.getCorreo())));
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void employeePurchasePagesRenderCustomerDetailsWithoutLazyLoadingFailure() throws Exception {
        TestIds ids = guardarDatosDePrueba();
        Rol rolCliente = rolRepository.findByNombre(RolNombre.CLIENTE).orElseThrow();
        Usuario cliente = new Usuario();
        cliente.setNombres("Cliente");
        cliente.setApellidos("Compra");
        cliente.setCorreo("cliente-compra-empleado@example.test");
        cliente.setPassword("not-used-by-this-test");
        cliente.setRol(rolCliente);
        cliente.setActivo(true);
        cliente.setBloqueado(false);
        cliente = usuarioRepository.saveAndFlush(cliente);

        Compra compra = new Compra();
        compra.setUsuario(cliente);
        compra.setFechaCompra(java.time.LocalDateTime.of(2026, 12, 7, 12, 0));
        compra.setTotal(new BigDecimal("12.50"));
        compra.setEstado(EstadoCompra.PENDIENTE);
        compraRepository.saveAndFlush(compra);
        Usuario empleado = usuarioRepository.findById(ids.empleadoId()).orElseThrow();
        autenticar(empleado.getCorreo(), "ROLE_EMPLEADO");

        try {
            mockMvc.perform(get("/empleado/compras"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("empleado/compras"))
                    .andExpect(content().string(containsString("Cliente Compra")));

            mockMvc.perform(get("/empleado/compras/fechas")
                            .param("inicio", "2026-12-07T00:00:00")
                            .param("fin", "2026-12-08T00:00:00"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("empleado/compras"))
                    .andExpect(content().string(containsString("Cliente Compra")));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void publicCatalogPagesShowActiveItemsAndHideInactiveOnes() throws Exception {
        TestIds ids = guardarDatosDePrueba();
        Coleccion coleccion = coleccionRepository.findById(ids.coleccionId()).orElseThrow();
        coleccion.setActiva(true);
        coleccionRepository.saveAndFlush(coleccion);
        Exposicion exposicion = exposicionRepository.findById(ids.exposicionId()).orElseThrow();
        exposicion.setActiva(true);
        exposicionRepository.saveAndFlush(exposicion);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/exposiciones\"")))
                .andExpect(content().string(containsString("href=\"/colecciones\"")));

        mockMvc.perform(get("/exposiciones"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogo/exposiciones"))
                .andExpect(content().string(containsString("Exposición de prueba")))
                .andExpect(content().string(containsString(
                        "/exposiciones/" + ids.exposicionId())));

        mockMvc.perform(get("/colecciones"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogo/colecciones"))
                .andExpect(content().string(containsString("Colección de prueba")))
                .andExpect(content().string(containsString(
                        "/colecciones/" + ids.coleccionId())));

        mockMvc.perform(get("/exposiciones/{id}", ids.exposicionId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("01/01/2026")));

        mockMvc.perform(get("/colecciones/{id}", ids.coleccionId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "class=\"catalog-eyebrow\">Prueba</p>")));

        exposicion.setActiva(false);
        exposicionRepository.saveAndFlush(exposicion);
        coleccion.setActiva(false);
        coleccionRepository.saveAndFlush(coleccion);

        mockMvc.perform(get("/exposiciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Exposición de prueba"))));
        mockMvc.perform(get("/colecciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Colección de prueba"))));

        mockMvc.perform(get("/exposiciones/{id}", ids.exposicionId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/colecciones/{id}", ids.coleccionId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void smithsonianCatalogSeedIsCreatedAndCanRunMoreThanOnce() throws Exception {
        inicializador.run();
        inicializador.run();

        assertEquals(1, coleccionRepository.findAll().stream()
                .filter(coleccion -> coleccion.getNombre().equals(
                        "Aviación histórica del National Air and Space Museum"))
                .count());
        assertEquals(1, exposicionRepository.findAll().stream()
                .filter(exposicion -> exposicion.getTitulo().equals(
                        "Nation of Speed"))
                .count());
    }

    @Test
    void customerPurchasePostPersistsTotalsAndDecrementsStock() throws Exception {
        TestIds ids = guardarDatosDePrueba();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin-forms@example.test",
                        "not-used-by-this-test",
                        List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"))));

        try {
            mockMvc.perform(post("/cliente/compras")
                            .param("productos[0].productoId", ids.productoId().toString())
                            .param("productos[0].cantidad", "2"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cliente/compras"));
        } finally {
            SecurityContextHolder.clearContext();
        }

        Compra compra = compraRepository.findAll().get(0);
        assertEquals(new BigDecimal("5.00"), compra.getTotal());
        assertEquals(3, productoRepository.findById(ids.productoId()).orElseThrow().getStock());
        assertEquals(1L, detalleCompraRepository.count());
    }

    @Test
    void editFormsUpdateProductsCollectionsExpositionsAndUsers() throws Exception {
        TestIds ids = guardarDatosDePrueba();

        try {
            autenticar("empleado-forms@example.test", "ROLE_EMPLEADO");
            mockMvc.perform(post("/empleado/productos/{id}/editar", ids.productoId())
                            .param("nombre", "Producto actualizado")
                            .param("descripcion", "Nueva descripción")
                            .param("precio", "4.75")
                            .param("stock", "9"))
                    .andExpect(status().is3xxRedirection());

            mockMvc.perform(post("/empleado/colecciones/{id}/editar", ids.coleccionId())
                            .param("nombre", "Colección actualizada")
                            .param("descripcion", "Nueva descripción")
                            .param("categoria", "Historia")
                            .param("imagenUrl", "https://example.test/coleccion.png"))
                    .andExpect(status().is3xxRedirection());

            mockMvc.perform(post("/empleado/exposiciones/{id}/editar", ids.exposicionId())
                            .param("titulo", "Exposición actualizada")
                            .param("descripcion", "Nueva descripción")
                            .param("ubicacion", "Sala central")
                            .param("fechaInicio", "2026-02-01")
                            .param("fechaFin", "2026-11-30")
                            .param("imagenUrl", "https://example.test/exposicion.png"))
                    .andExpect(status().is3xxRedirection());

            autenticar("admin-forms@example.test", "ROLE_ADMINISTRADOR");
            mockMvc.perform(post("/admin/usuarios/{id}/editar", ids.usuarioId())
                            .param("nombres", "Admin actualizado")
                            .param("apellidos", "Prueba")
                            .param("correo", "admin-actualizado@example.test"))
                    .andExpect(status().is3xxRedirection());
        } finally {
            SecurityContextHolder.clearContext();
        }

        assertEquals("Producto actualizado",
                productoRepository.findById(ids.productoId()).orElseThrow().getNombre());
        assertEquals("Colección actualizada",
                coleccionRepository.findById(ids.coleccionId()).orElseThrow().getNombre());
        assertEquals("Exposición actualizada",
                exposicionRepository.findById(ids.exposicionId()).orElseThrow().getTitulo());
        assertEquals("admin-actualizado@example.test",
                usuarioRepository.findById(ids.usuarioId()).orElseThrow().getCorreo());
    }

    private void autenticar(String correo, String rol) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        correo, "not-used-by-this-test",
                        List.of(new SimpleGrantedAuthority(rol))));
    }

    private TestIds guardarDatosDePrueba() {
        Producto producto = new Producto();
        producto.setNombre("Producto de prueba");
        producto.setDescripcion("Descripción");
        producto.setPrecio(new BigDecimal("2.50"));
        producto.setStock(5);
        producto.setActivo(true);
        producto = productoRepository.saveAndFlush(producto);

        Coleccion coleccion = new Coleccion();
        coleccion.setNombre("Colección de prueba");
        coleccion.setDescripcion("Descripción");
        coleccion.setCategoria("Prueba");
        coleccion.setActiva(false);
        coleccion = coleccionRepository.saveAndFlush(coleccion);

        Exposicion exposicion = new Exposicion();
        exposicion.setTitulo("Exposición de prueba");
        exposicion.setDescripcion("Descripción");
        exposicion.setUbicacion("Museo");
        exposicion.setFechaInicio(LocalDate.of(2026, 1, 1));
        exposicion.setFechaFin(LocalDate.of(2026, 12, 31));
        exposicion.setActiva(false);
        exposicion = exposicionRepository.saveAndFlush(exposicion);

        Rol rol = rolRepository.findByNombre(RolNombre.ADMINISTRADOR).orElseThrow();
        Usuario usuario = new Usuario();
        usuario.setNombres("Admin");
        usuario.setApellidos("Prueba");
        usuario.setCorreo("admin-forms@example.test");
        usuario.setPassword("not-used-by-this-test");
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuario.setBloqueado(false);
        usuario = usuarioRepository.saveAndFlush(usuario);

        Rol rolEmpleado = rolRepository.findByNombre(RolNombre.EMPLEADO).orElseThrow();
        Usuario empleado = new Usuario();
        empleado.setNombres("Empleado");
        empleado.setApellidos("Prueba");
        empleado.setCorreo("empleado-forms@example.test");
        empleado.setPassword("not-used-by-this-test");
        empleado.setRol(rolEmpleado);
        empleado.setActivo(true);
        empleado.setBloqueado(false);
        empleado = usuarioRepository.saveAndFlush(empleado);

        return new TestIds(
                producto.getId(),
                coleccion.getId(),
                exposicion.getId(),
                usuario.getId(),
                empleado.getId());
    }

    private record TestIds(
            Long productoId,
            Long coleccionId,
            Long exposicionId,
            Long usuarioId,
            Long empleadoId) {
    }
}
