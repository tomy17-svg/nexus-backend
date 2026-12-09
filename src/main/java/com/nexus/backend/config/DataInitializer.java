package com.nexus.backend.config;

import com.nexus.backend.entity.Juego;
import com.nexus.backend.entity.Rol;
import com.nexus.backend.entity.Usuario;
import com.nexus.backend.repository.JuegoRepository;
import com.nexus.backend.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Datos iniciales para poder usar y demostrar el sistema desde el primer arranque:
 * un administrador, un cliente de prueba y el catálogo base. Solo inserta si no existen.
 */
@Component
@ConditionalOnProperty(name = "nexus.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final JuegoRepository juegoRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final boolean crearClienteDemo;
    private final boolean catalogoAmpliado;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           JuegoRepository juegoRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${nexus.admin.email}") String adminEmail,
                           @Value("${nexus.admin.password}") String adminPassword,
                           @Value("${nexus.seed.demo-client:false}") boolean crearClienteDemo,
                           @Value("${nexus.catalog.expanded.enabled:false}") boolean catalogoAmpliado) {
        this.usuarioRepository = usuarioRepository;
        this.juegoRepository = juegoRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail.trim().toLowerCase();
        this.adminPassword = adminPassword;
        this.crearClienteDemo = crearClienteDemo;
        this.catalogoAmpliado = catalogoAmpliado;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN)==0 || (!adminPassword.isBlank() && !usuarioRepository.existsByEmail(adminEmail))) {
            if(!com.nexus.backend.service.PerfilRules.correo(adminEmail) || adminPassword.length()<4 || adminPassword.length()>10) throw new IllegalStateException("Configura ADMIN_EMAIL permitido y ADMIN_PASSWORD de 4 a 10 caracteres antes de crear el administrador inicial.");
            crearUsuarioSiNoExiste("Administrador Nexus", "admin", adminEmail, adminPassword, Rol.ADMIN);
            if(usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN)==0) throw new IllegalStateException("La cuenta inicial ya existe sin rol ADMIN activo. Configura otro correo administrativo o recupera el acceso con el responsable de la base de datos.");
        }
        if (crearClienteDemo) log.warn("El usuario demo automático está deshabilitado; crear clientes desde Registro.");
        if (juegoRepository.count() == 0) {
            juegoRepository.saveAll(catalogoInicial());
            log.info("Catálogo inicial cargado ({} juegos).", juegoRepository.count());
        }
        if (catalogoAmpliado) {
            int agregados = 0;
            for (Juego nuevo : CatalogoExtendido.juegos()) {
                if (!juegoRepository.existsByTituloIgnoreCase(nuevo.getTitulo())) {
                    juegoRepository.save(nuevo);
                    agregados++;
                }
            }
            log.info("Catálogo ampliado: {} juegos nuevos; total {}.", agregados, juegoRepository.count());
        }
    }

    private void crearUsuarioSiNoExiste(String nombre, String alias, String email, String password, Rol rol) {
        if (usuarioRepository.existsByEmail(email)) return;
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setAlias(alias);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setRegion("Región Metropolitana de Santiago");
        u.setRol(rol);
        u.setActivo(true);
        usuarioRepository.save(u);
        log.info("Usuario inicial creado: {} ({})", email, rol);
    }

    private List<Juego> catalogoInicial() {
        return List.of(
                juego("Grand Theft Auto VI", "Mundo Abierto", "99.99", 0, 15,
                        "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=600&auto=format&fit=crop&q=80",
                        "Explora el estado de Leonida y Vice City en el mundo abierto más ambicioso jamás creado."),
                juego("Cyberpunk 2077", "Acción / RPG", "44.99", 15, 3,
                        "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=600&auto=format&fit=crop&q=80",
                        "RPG de acción en mundo abierto ambientado en Night City, una megalópolis obsesionada con el poder."),
                juego("EA SPORTS FC 27", "Deportes", "80.99", 0, 20,
                        "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=600&auto=format&fit=crop&q=80",
                        "Vive el fútbol mundial con tecnología HyperMotionV, ligas licenciadas y modos competitivos online."),
                juego("God of War Ragnarök", "Aventura", "50.99", 20, 2,
                        "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=600&auto=format&fit=crop&q=80",
                        "Kratos y Atreus viajan por los Nueve Reinos en busca de respuestas antes del Ragnarök."),
                juego("Minecraft Java & Bedrock", "Sandbox", "26.95", 10, 30,
                        "https://images.unsplash.com/photo-1607853202273-797f1c22a38e?w=600&auto=format&fit=crop&q=80",
                        "Construye, explora y sobrevive en mundos infinitos junto a tus amigos."),
                juego("Elden Ring: Shadow of the Erdtree", "Acción / RPG", "59.99", 0, 4,
                        "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&auto=format&fit=crop&q=80",
                        "Adéntrate en la Tierra Sombría y descubre nuevos jefes, armas y misterios del RPG de FromSoftware.")
        );
    }

    private Juego juego(String titulo, String categoria, String precio, int descuento, int stock,
                        String imagen, String descripcion) {
        Juego j = new Juego();
        j.setTitulo(titulo);
        j.setTipoJuego("Licencia digital");
        j.setCategoria(categoria);
        j.setPrecio(new BigDecimal(precio));
        j.setDescuento(descuento);
        j.setStock(stock);
        j.setImagenUrl(imagen);
        j.setDescripcion(descripcion);
        return j;
    }
}
