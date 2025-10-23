# ProfileGUI - Plugin de Perfiles para Minecraft

Un plugin profesional para Paper que muestra perfiles de jugadores con estadísticas detalladas, animaciones dinámicas y configuración completa usando placeholders.

## 🎯 ¿Qué hace este plugin?

ProfileGUI te permite ver perfiles completos de jugadores con estadísticas, información del mundo, animaciones de cristales y todo completamente configurable desde `config.yml` usando placeholders.

### ✨ Características principales:

- **🎨 GUI Completamente Configurable**: Cada slot es personalizable con título, lore, item y placeholders
- **👤 Cabeza del Jugador Personalizable**: Lore completo con estadísticas usando placeholders
- **🌈 Animaciones Dinámicas**: Cristales arcoíris, brillantes y de fuego
- **📊 Estadísticas Detalladas**: Vida, comida, experiencia, kills, muertes, etc.
- **🌍 Información del Mundo**: Ubicación, tiempo jugado, clima, etc.
- **🔄 Comando Reload**: Recarga la configuración sin reiniciar el servidor
- **🛡️ Seguridad Completa**: Anti-duplicación, anti-robo, anti-drag
- **🔌 Integración Total**: PlaceholderAPI, SkinsRestorer, Vault
- **⚡ Alto Rendimiento**: Carga asíncrona, cache inteligente, cleanup automático

## 📋 Comandos

### `/playerprofile <jugador>`
Abre una GUI con el perfil completo y estadísticas del jugador.

**Permiso**: `profilegui.profile.use`
**Ejemplo**: `/playerprofile Notch`

### `/playerprofile reload`
Recarga la configuración del plugin sin reiniciar el servidor.

**Permiso**: `profilegui.reload`
**Ejemplo**: `/playerprofile reload`

## 🔐 Permisos

| Permiso | Descripción | Por defecto |
|---------|-------------|-------------|
| `profilegui.profile.use` | Permite usar el comando `/playerprofile` | op |
| `profilegui.reload` | Permite usar el comando reload | op |

## 📦 Dependencias

### Obligatorias:
- **Paper 1.21+** (no funciona con Spigot o Bukkit)

### Opcionales (pero recomendadas):
- **PlaceholderAPI**: Para placeholders avanzados
- **SkinsRestorer**: Para skins personalizadas
- **Vault**: Para información económica

## 🚀 Instalación

### Método 1: Compilar desde código
```bash
# Windows
build.bat

# Linux/Mac
./build.sh
```


2. Colócalo en la carpeta `plugins/`
3. Reinicia el servidor
4. ¡Configura y disfruta!

## ⚙️ Configuración Avanzada

### 🎯 Sistema de Slots Configurables

El plugin usa un sistema revolucionario donde cada slot es completamente configurable:

```yaml
profile-gui:
  slots:
    # Slot 22 - Cabeza del Jugador (Centro del menú)
    22:
      titulo: "&6&lPerfil de %player_name%"
      lore:
        - "&7═══════════════════════"
        - "&e&lInformación del Jugador"
        - "&7"
        - "&7Nombre: &f%player_name%"
        - "&7UUID: &f%player_uuid%"
        - "&7Vida: &c%player_health%&7/20"
        - "&7Hambre: &6%player_food_level%&7/20"
        - "&7Nivel: &b%player_level%"
        - "&7Exp: &b%player_exp%&7%"
        - "&7"
        - "&7═══════════════════════"
        - "&e&lEstadísticas"
        - "&7"
        - "&7Jugadores Matados: &e%statistic_player_kills%"
        - "&7Muertes: &c%statistic_deaths%"
        - "&7Mobs Matados: &5%statistic_mob_kills%"
        - "&7Animales Criados: &a%statistic_animals_bred%"
        - "&7Peces Pescaos: &9%statistic_fish_caught%"
        - "&7"
        - "&7═══════════════════════"
        - "&e&lInformación del Mundo"
        - "&7"
        - "&7Mundo: &a%player_world%"
        - "&7Ubicación: &b%player_x%, %player_y%, %player_z%"
        - "&7Tiempo Jugado: &d%statistic_play_one_minute%"
        - "&7Hora Actual: &6%player_world_time%"
        - "&7Clima: &e%player_world_weather%"
        - "&7"
        - "&a&l¡Haz clic para ver el perfil detallado!"
      item: "PLAYER_HEAD"
      enabled: true
    
    # Otros slots personalizables...
    37:
      titulo: "&c&lJugadores Matados"
      lore:
        - "&7Muertes: &e%statistic_player_kills%"
        - "&7PvP Kills: &e%statistic_player_kills%"
      item: "DIAMOND_SWORD"
      enabled: true
```

### 🎨 Animaciones Configurables

```yaml
animations:
  enabled: true
  
  animations:
    rainbow-crystals:
      enabled: true
      interval: 10
      materials:
        - "RED_STAINED_GLASS_PANE"
        - "ORANGE_STAINED_GLASS_PANE"
        - "YELLOW_STAINED_GLASS_PANE"
        - "LIME_STAINED_GLASS_PANE"
        - "GREEN_STAINED_GLASS_PANE"
        - "CYAN_STAINED_GLASS_PANE"
        - "LIGHT_BLUE_STAINED_GLASS_PANE"
        - "BLUE_STAINED_GLASS_PANE"
        - "PURPLE_STAINED_GLASS_PANE"
        - "MAGENTA_STAINED_GLASS_PANE"
        - "PINK_STAINED_GLASS_PANE"
      lore:
        - "&7Cristal animado"
        - "&7Cambia de color automáticamente"
      slots:
        - 0
        - 1
        - 2
        - 3
        - 4
        - 5
        - 6
        - 7
        - 8
        - 9
        - 17
        - 18
        - 26
        - 27
        - 35
        - 36
        - 44
        - 45
        - 46
        - 47
        - 48
        - 50
        - 51
        - 52
        - 53
```

### 📊 Placeholders Disponibles

**Información Básica:**
- `%player_name%` - Nombre del jugador
- `%player_uuid%` - UUID del jugador
- `%player_health%` - Vida actual
- `%player_food_level%` - Nivel de hambre
- `%player_level%` - Nivel de experiencia
- `%player_exp%` - Porcentaje de experiencia

**Información del Mundo:**
- `%player_world%` - Mundo actual
- `%player_x%`, `%player_y%`, `%player_z%` - Coordenadas
- `%player_world_time%` - Tiempo del mundo
- `%player_world_weather%` - Clima actual

**Estadísticas:**
- `%statistic_player_kills%` - Muertes de jugadores
- `%statistic_deaths%` - Muertes del jugador
- `%statistic_mob_kills%` - Muertes de mobs
- `%statistic_animals_bred%` - Animales criados
- `%statistic_fish_caught%` - Peces pescados
- `%statistic_play_one_minute%` - Tiempo jugado

**PlaceholderAPI:**
- Soporte completo para todos los placeholders de PlaceholderAPI
- `%vault_eco_balance_formatted%` - Balance económico
- Y muchos más...

### 🎯 Numeración de Slots

```
Fila 1:  [ 0] [ 1] [ 2] [ 3] [ 4] [ 5] [ 6] [ 7] [ 8]
Fila 2:  [ 9] [10] [11] [12] [13] [14] [15] [16] [17]
Fila 3:  [18] [19] [20] [21] [22] [23] [24] [25] [26]  <- CENTRO
         [  ] [  ] [  ] [  ] [👤] [  ] [  ] [  ] [  ]
Fila 4:  [27] [28] [29] [30] [31] [32] [33] [34] [35]
Fila 5:  [36] [37] [38] [39] [40] [41] [42] [43] [44]
Fila 6:  [45] [46] [47] [48] [49] [50] [51] [52] [53]
```

## 🔧 Características Técnicas

### 🛡️ Seguridad
- **Anti-duplicación**: No se pueden duplicar items
- **Anti-robo**: No se pueden sacar items de la GUI
- **Anti-drag**: No se pueden arrastrar items
- **Cleanup automático**: Limpia GUIs expiradas cada 5 minutos
- **Validación de slots**: Verifica que los slots sean válidos

### ⚡ Rendimiento
- **Carga asíncrona**: Las skins se cargan en background
- **Cache inteligente**: Evita requests repetidos
- **Cleanup automático**: Libera memoria automáticamente
- **Animaciones optimizadas**: Solo animan slots de fondo

### 🔌 Integraciones
- **PlaceholderAPI**: Soporte completo para placeholders
- **SkinsRestorer**: Integración nativa
- **Vault**: Información económica
- **Mojang API**: Fallback automático

## 🐛 Troubleshooting

### El plugin no carga perfiles
1. Verifica que el jugador esté online
2. Revisa la configuración de slots
3. Activa debug: `debug.enabled: true`

### Error de permisos
1. Verifica que el jugador tenga el permiso correcto
2. Revisa la configuración de permisos

### GUI no se abre
1. Verifica que el tamaño de GUI sea válido (múltiplo de 9)
2. Revisa los logs del servidor para errores
3. Asegúrate de que los materiales existen

### Animaciones no funcionan
1. Verifica que `animations.enabled: true`
2. Revisa que los slots de animación no interfieran con el contenido
3. Comprueba que los materiales de animación existen

## 💻 API para Desarrolladores

```java
// Obtener instancia del plugin
ProfileGuiPlugin plugin = ProfileGuiPlugin.getInstance();

// Abrir GUI de perfil
PlayerProfileGui profileGui = new PlayerProfileGui(plugin, player, targetPlayer);
profileGui.openGui();

// Verificar integraciones
if (plugin.isPlaceholderAPIAvailable()) {
    // Usar placeholders
}

if (plugin.isSkinsRestorerAvailable()) {
    // Usar SkinsRestorer
}

// Recargar configuración
plugin.reloadConfig();
plugin.getAnimationManager().reloadAnimations();
```

## 📝 Changelog

### v1.0.0
- ✅ Sistema de slots completamente configurable
- ✅ Cabeza del jugador personalizable con placeholders
- ✅ Animaciones dinámicas (rainbow, shiny, fire crystals)
- ✅ Comando reload para recargar configuración
- ✅ Soporte completo para PlaceholderAPI
- ✅ Integración con SkinsRestorer y Vault
- ✅ Sistema de seguridad robusto
- ✅ Configuración en español
- ✅ Alto rendimiento y optimización



## 👨‍💻 Autor

**ElAnti** - Desarrollador de plugins para Minecraft

---

*Hecho con amor y mucho café por ElAnti* ☕

*Si te gusta el plugin, dale una estrella al repo!* ⭐