package com.nexus.backend.config;

import com.nexus.backend.entity.Juego;
import java.math.BigDecimal;
import java.util.List;

/**
 * Catálogo adicional de demostración para la evaluación académica.
 * Títulos y portadas enlazados a Steam; precios/stock son datos ficticios de prueba.
 * No acredita la venta de licencias oficiales ni concede derechos sobre las imágenes.
 */
final class CatalogoExtendido {
    private CatalogoExtendido() {}

    static List<Juego> juegos() {
        return List.of(
                juego("Baldur’s Gate 3", "Rol / Fantasía", "59.99", 15, 22, 1086940, "Una aventura de rol con decisiones, combates por turnos y libertad de exploración."),
                juego("ELDEN RING", "Acción / RPG", "59.99", 10, 18, 1245620, "Un mundo de fantasía oscuro con exploración, desafíos y jefes memorables."),
                juego("Red Dead Redemption 2", "Mundo Abierto", "59.99", 25, 16, 1174180, "Una historia del lejano oeste en un mundo abierto lleno de detalles."),
                juego("Hogwarts Legacy", "Aventura", "59.99", 30, 26, 990080, "Explora Hogwarts y sus alrededores en una aventura mágica de mundo abierto."),
                juego("The Witcher 3: Wild Hunt", "Rol / Fantasía", "39.99", 35, 21, 292030, "Acompaña a Geralt en una historia épica de contratos, monstruos y decisiones."),
                juego("Forza Horizon 5", "Carreras", "59.99", 20, 24, 1551360, "Velocidad y exploración en un festival de automovilismo por México."),
                juego("Resident Evil 4", "Terror", "59.99", 20, 14, 2050650, "Acción y supervivencia en la reinterpretación de un clásico del terror."),
                juego("Hades", "Indie", "24.99", 20, 33, 1145360, "Escapa del inframundo en un roguelike rápido con historia y acción."),
                juego("Hades II", "Indie", "29.99", 10, 28, 1145350, "Explora un nuevo capítulo mitológico con combate roguelike y poderes."),
                juego("Stardew Valley", "Simulación", "14.99", 15, 42, 413150, "Cultiva, pesca, construye amistades y descubre una comunidad encantadora."),
                juego("Hollow Knight", "Indie", "14.99", 15, 29, 367520, "Recorre un reino subterráneo de insectos y secretos en un metroidvania."),
                juego("Cuphead", "Indie", "19.99", 20, 20, 268910, "Acción de plataformas con jefes exigentes y animación de estilo clásico."),
                juego("DOOM Eternal", "Shooter", "39.99", 25, 19, 782330, "Combate demonios a gran velocidad con acción en primera persona."),
                juego("Sekiro: Shadows Die Twice", "Acción", "59.99", 15, 12, 814380, "Domina el combate de precisión en el Japón del período Sengoku."),
                juego("DARK SOULS III", "Acción / RPG", "59.99", 20, 16, 374320, "Enfrenta desafíos oscuros en un mundo interconectado y misterioso."),
                juego("Marvel’s Spider-Man Remastered", "Aventura", "59.99", 15, 22, 1817070, "Recorre Nueva York como Spider-Man en una aventura de acción narrativa."),
                juego("Marvel’s Spider-Man: Miles Morales", "Aventura", "49.99", 20, 17, 1817190, "Vive una historia de héroes en la ciudad con Miles Morales."),
                juego("The Last of Us Part I", "Aventura", "59.99", 20, 21, 1888930, "Atraviesa un mundo posapocalíptico en una intensa aventura narrativa."),
                juego("It Takes Two", "Cooperativo", "39.99", 20, 27, 1426210, "Resuelve desafíos creativos en una experiencia cooperativa para dos."),
                juego("No Man’s Sky", "Exploración", "59.99", 25, 30, 275850, "Explora planetas, construye bases y viaja por una galaxia enorme."),
                juego("Subnautica", "Supervivencia", "29.99", 15, 32, 264710, "Sobrevive y explora misterios bajo el océano de un planeta alienígena."),
                juego("Dead Cells", "Indie", "24.99", 15, 37, 588650, "Combate veloz y exploración roguelite en castillos cambiantes."),
                juego("Cult of the Lamb", "Indie", "24.99", 20, 26, 1313140, "Dirige una comunidad peculiar en una aventura llena de acción y estrategia."),
                juego("Black Myth: Wukong", "Acción / RPG", "59.99", 10, 17, 2358720, "Acción inspirada en la mitología china con combates espectaculares."),
                juego("HELLDIVERS 2", "Cooperativo", "39.99", 10, 34, 553850, "Únete a misiones cooperativas para defender la Super Tierra."),
                juego("Warhammer 40,000: Space Marine 2", "Shooter", "59.99", 20, 19, 2183900, "Batallas intensas contra enjambres alienígenas en un universo de ciencia ficción."),
                juego("Palworld", "Supervivencia", "29.99", 10, 25, 1623730, "Construye bases, explora y encuentra criaturas en un mundo abierto."),
                juego("Monster Hunter: World", "Acción / RPG", "29.99", 25, 23, 582010, "Rastrea y caza criaturas gigantes en ecosistemas complejos."),
                juego("Monster Hunter Wilds", "Acción / RPG", "69.99", 10, 15, 2246340, "Aventúrate en territorios salvajes y enfréntate a grandes monstruos."),
                juego("Satisfactory", "Simulación", "39.99", 10, 24, 526870, "Diseña fábricas automatizadas en un planeta lleno de recursos."),
                juego("Sid Meier’s Civilization VI", "Estrategia", "29.99", 25, 21, 289070, "Construye una civilización desde sus orígenes hasta la era moderna."),
                juego("Rust", "Supervivencia", "39.99", 15, 32, 252490, "Sobrevive, construye refugios y explora un mundo competitivo."),
                juego("Project Zomboid", "Supervivencia", "19.99", 10, 31, 108600, "Supervivencia zombi con un profundo sistema de objetos y recursos."),
                juego("Phasmophobia", "Terror", "19.99", 10, 28, 739630, "Investiga fenómenos paranormales con amigos en partidas cooperativas."),
                juego("Lethal Company", "Cooperativo", "9.99", 10, 30, 1966720, "Explora instalaciones inquietantes junto a tu equipo y recupera recursos."),
                juego("Control Ultimate Edition", "Acción", "39.99", 20, 20, 870780, "Descubre los misterios de un edificio cambiante y poderes sobrenaturales."),
                juego("Horizon Forbidden West Complete Edition", "Aventura", "59.99", 20, 17, 2420110, "Acompaña a Aloy en territorios llenos de máquinas y secretos."),
                juego("Lies of P", "Acción / RPG", "59.99", 20, 22, 1627720, "Un RPG de acción oscuro inspirado en el cuento de Pinocho."),
                juego("Portal 2", "Puzles", "9.99", 10, 40, 620, "Resuelve rompecabezas con portales y una narrativa ingeniosa."),
                juego("Sons of the Forest", "Supervivencia", "29.99", 15, 20, 1326470, "Explora una isla hostil, construye refugios y descubre sus misterios.")
        );
    }

    private static Juego juego(String titulo, String categoria, String precio, int descuento, int stock,
                               int steamAppId, String descripcion) {
        Juego j = new Juego();
        j.setTitulo(titulo);
        j.setTipoJuego("Licencia digital (demo)");
        j.setCategoria(categoria);
        j.setPrecio(new BigDecimal(precio));
        j.setDescuento(descuento);
        j.setStock(stock);
        j.setImagenUrl("https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/" + steamAppId + "/header.jpg");
        j.setDescripcion(descripcion);
        return j;
    }
}
