package utez.edu.mx.cotizaviaje.kernel;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import utez.edu.mx.cotizaviaje.modules.auth.Rol;
import utez.edu.mx.cotizaviaje.modules.auth.Usuario;
import utez.edu.mx.cotizaviaje.modules.auth.UsuarioRepository;
import utez.edu.mx.cotizaviaje.modules.clientes.Cliente;
import utez.edu.mx.cotizaviaje.modules.clientes.ClienteRepository;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionRepository;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.CotizacionService;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionRequest;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.CotizacionResponse;
import utez.edu.mx.cotizaviaje.modules.cotizaciones.dto.ItemRequest;
import utez.edu.mx.cotizaviaje.modules.servicios.Servicio;
import utez.edu.mx.cotizaviaje.modules.servicios.ServicioRepository;
import utez.edu.mx.cotizaviaje.modules.servicios.TipoServicio;
import utez.edu.mx.cotizaviaje.modules.servicios.UnidadServicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final ServicioRepository servicioRepository;
    private final CotizacionRepository cotizacionRepository;
    private final CotizacionService cotizacionService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.user}")
    private String adminUser;

    @Value("${app.admin.pass}")
    private String adminPass;

    @Value("${app.superadmin.user}")
    private String superadminUser;

    @Value("${app.superadmin.pass}")
    private String superadminPass;

    @Value("${app.operador.user}")
    private String operadorUser;

    @Value("${app.operador.pass}")
    private String operadorPass;

    @Override
    public void run(String... args) {
        seedUsuarios();
        seedClientes();
        seedServicios();
        seedCotizaciones();
    }

    private void seedUsuarios() {
        crearUsuario(superadminUser, superadminPass, "Super Administrador", Rol.SUPERADMIN);
        crearUsuario(adminUser, adminPass, "Administrador", Rol.ADMIN);
        crearUsuario(operadorUser, operadorPass, "Operador", Rol.OPERADOR);
    }

    private void crearUsuario(String username, String password, String nombre, Rol rol) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return;
        }

        if (usuarioRepository.findByUsername(username.trim()).isPresent()) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username.trim());
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setNombre(nombre);
        usuario.setRol(rol);
        usuarioRepository.save(usuario);
    }

    private void seedClientes() {
        if (clienteRepository.count() > 0) {
            return;
        }

        crearCliente("Mariana López", "Grupo Solar", "mariana@gruposolar.mx", "555 123 4567",
                "Prefiere viajar en temporada baja");
        crearCliente("Carlos Ramírez", "", "carlos.ramirez@mail.com", "555 987 6543",
                "Viaja con familia, 2 menores");
        crearCliente("Laura Méndez", "Viajes del Valle", "laura@viajesdelvalle.mx", "555 222 3344",
                "Cliente corporativo, viajes de equipo");
    }

    private void crearCliente(String nombre, String empresa, String email, String telefono, String notas) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setEmpresa(empresa);
        cliente.setEmail(email);
        cliente.setTelefono(telefono);
        cliente.setNotas(notas);
        clienteRepository.save(cliente);
    }

    private void seedServicios() {
        if (servicioRepository.count() > 0) {
            return;
        }

        crearServicio(TipoServicio.HOTEL, "Riu Hotels", "Hotel Riu Cancún - habitación doble", "2400.00", UnidadServicio.NOCHE);
        crearServicio(TipoServicio.HOTEL, "Posadas", "Hotel Posadas Los Cabos - suite", "3100.00", UnidadServicio.NOCHE);
        crearServicio(TipoServicio.HOTEL, "Hotel Centro", "Hotel Centro CDMX - habitación doble", "1450.00", UnidadServicio.NOCHE);
        crearServicio(TipoServicio.TOUR, "Xcaret", "Tour Chichén Itzá con comida", "950.00", UnidadServicio.PERSONA);
        crearServicio(TipoServicio.TOUR, "Capital Tours", "Tour centro histórico CDMX", "450.00", UnidadServicio.PERSONA);
        crearServicio(TipoServicio.TRASLADO, "Transfers MX", "Traslado aeropuerto - hotel", "1200.00", UnidadServicio.GRUPO);
        crearServicio(TipoServicio.VUELO, "Aeroméxico", "Vuelo redondo CDMX - Cancún", "3200.00", UnidadServicio.PERSONA);
        crearServicio(TipoServicio.VUELO, "Volaris", "Vuelo redondo CDMX - Los Cabos", "4200.00", UnidadServicio.PERSONA);
    }

    private void crearServicio(TipoServicio tipo, String proveedor, String descripcion,
                               String costo, UnidadServicio unidad) {
        Servicio servicio = new Servicio();
        servicio.setTipo(tipo);
        servicio.setProveedor(proveedor);
        servicio.setDescripcion(descripcion);
        servicio.setCosto(new BigDecimal(costo));
        servicio.setUnidad(unidad);
        servicio.setActivo(true);
        servicioRepository.save(servicio);
    }

    private void seedCotizaciones() {
        if (cotizacionRepository.count() > 0) {
            return;
        }

        List<Cliente> clientes = clienteRepository.findAllByOrderByNombreAsc();

        if (clientes.size() < 3) {
            return;
        }

        Servicio hotelCancun = buscar("Hotel Riu Cancún - habitación doble");
        Servicio hotelCabos = buscar("Hotel Posadas Los Cabos - suite");
        Servicio hotelCdmx = buscar("Hotel Centro CDMX - habitación doble");
        Servicio tourChichen = buscar("Tour Chichén Itzá con comida");
        Servicio tourCdmx = buscar("Tour centro histórico CDMX");
        Servicio traslado = buscar("Traslado aeropuerto - hotel");
        Servicio vueloCancun = buscar("Vuelo redondo CDMX - Cancún");
        Servicio vueloCabos = buscar("Vuelo redondo CDMX - Los Cabos");

        LocalDate hoy = LocalDate.now();

        CotizacionResponse primera = crear(
                clientes.get(1).getId(), "Cancún, Quintana Roo",
                hoy.plusDays(20), hoy.plusDays(25), 2, 0,
                "15", "16", 15,
                "Incluye traslados y tours. No incluye alimentos fuera del hotel.",
                hoy.plusDays(2),
                List.of(
                        new ItemRequest(hotelCancun.getId(), hotelCancun.getDescripcion(), 5, hotelCancun.getCosto()),
                        new ItemRequest(tourChichen.getId(), tourChichen.getDescripcion(), 2, tourChichen.getCosto()),
                        new ItemRequest(traslado.getId(), traslado.getDescripcion(), 1, traslado.getCosto())
                ));

        CotizacionResponse segunda = crear(
                clientes.get(0).getId(), "Los Cabos, Baja California Sur",
                hoy.plusDays(15), hoy.plusDays(19), 2, 1,
                "15", "16", 15,
                "Habitación con vista al mar y vuelos redondos.",
                hoy,
                List.of(
                        new ItemRequest(hotelCabos.getId(), hotelCabos.getDescripcion(), 4, hotelCabos.getCosto()),
                        new ItemRequest(vueloCabos.getId(), vueloCabos.getDescripcion(), 3, vueloCabos.getCosto())
                ));
        cotizacionService.cambiarEstado(segunda.id(), "ENVIADA");

        CotizacionResponse tercera = crear(
                clientes.get(2).getId(), "Ciudad de México",
                hoy.plusDays(10), hoy.plusDays(12), 10, 0,
                "12", "16", 15,
                "Viaje de equipo. Requiere factura.",
                null,
                List.of(
                        new ItemRequest(tourCdmx.getId(), tourCdmx.getDescripcion(), 10, tourCdmx.getCosto()),
                        new ItemRequest(traslado.getId(), traslado.getDescripcion(), 1, traslado.getCosto())
                ));
        cotizacionService.cambiarEstado(tercera.id(), "ENVIADA");
        cotizacionService.cambiarEstado(tercera.id(), "GANADA");

        CotizacionResponse cuarta = crear(
                clientes.get(1).getId(), "Mérida, Yucatán",
                hoy.plusDays(30), hoy.plusDays(34), 2, 2,
                "18", "16", 15,
                "Opción económica con tours incluidos.",
                hoy.plusDays(5),
                List.of(
                        new ItemRequest(hotelCdmx.getId(), hotelCdmx.getDescripcion(), 4, hotelCdmx.getCosto()),
                        new ItemRequest(tourChichen.getId(), tourChichen.getDescripcion(), 4, tourChichen.getCosto())
                ));
        cotizacionService.cambiarEstado(cuarta.id(), "ENVIADA");
        cotizacionService.cambiarEstado(cuarta.id(), "PERDIDA");

        crear(
                clientes.get(0).getId(), "Puerto Vallarta, Jalisco",
                hoy.plusDays(45), hoy.plusDays(50), 2, 0,
                "15", "16", 15,
                "Escapada de fin de semana.",
                null,
                List.of(
                        new ItemRequest(hotelCancun.getId(), hotelCancun.getDescripcion(), 5, hotelCancun.getCosto()),
                        new ItemRequest(vueloCancun.getId(), vueloCancun.getDescripcion(), 2, vueloCancun.getCosto())
                ));

        System.out.println("Datos demo cargados: " + primera.folio());
    }

    private Servicio buscar(String descripcion) {
        return servicioRepository.findAllByOrderByTipoAscDescripcionAsc().stream()
                .filter(servicio -> servicio.getDescripcion().equals(descripcion))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Servicio demo no encontrado: " + descripcion));
    }

    private CotizacionResponse crear(Long clienteId, String destino, LocalDate inicio, LocalDate fin,
                                     int adultos, int menores, String margen, String iva, int validez,
                                     String notas, LocalDate seguimiento, List<ItemRequest> items) {
        CotizacionRequest request = new CotizacionRequest(
                clienteId, destino, inicio, fin, adultos, menores,
                new BigDecimal(margen), new BigDecimal(iva), validez,
                notas, seguimiento, items);

        Object data = cotizacionService.save(request).getBody().getData();
        return (CotizacionResponse) data;
    }
}
