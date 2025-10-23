# Sistema de Animaciones - ProfileGUI

## Descripción

El sistema de animaciones permite crear efectos visuales dinámicos en los cristales del GUI, cambiando automáticamente de color, material y texto cada ciertos ticks. Es completamente configurable desde el `config.yml`.

## Características

- ✅ **Animaciones personalizables**: Crea tus propias animaciones con materiales, colores y textos únicos
- ✅ **Múltiples animaciones simultáneas**: Puedes tener varias animaciones ejecutándose al mismo tiempo
- ✅ **Control de velocidad**: Ajusta la velocidad de las animaciones con el parámetro `interval`
- ✅ **Slots específicos**: Define exactamente qué slots del inventario se animarán
- ✅ **Nombres y lore dinámicos**: Los items pueden cambiar de nombre y descripción durante la animación
- ✅ **Fácil configuración**: Todo se configura desde el `config.yml` sin necesidad de recompilar

## Configuración

### Estructura básica en config.yml

```yaml
animations:
  enabled: true  # Activar/desactivar todas las animaciones
  
  animations:
    nombre-animacion:
      enabled: true
      interval: 10  # Ticks entre cambios (20 ticks = 1 segundo)
      materials:
        - "RED_STAINED_GLASS_PANE"
        - "BLUE_STAINED_GLASS_PANE"
      display-names:
        - "&c&lCristal Rojo"
        - "&9&lCristal Azul"
      lore:
        - "&7Cristal animado"
      slots:
        - 0
        - 1
        - 2
```

### Parámetros explicados

- **enabled**: `true/false` - Activa o desactiva esta animación específica
- **interval**: Número de ticks entre cambios (recomendado: 5-20)
- **materials**: Lista de materiales que se alternarán
- **display-names**: Nombres que se alternarán (opcional, debe coincidir con materials)
- **lore**: Descripción estática que aparecerá en todos los items
- **slots**: Posiciones del inventario donde se aplicará la animación (0-53)

## Ejemplos de Animaciones

### 1. Cristales Arcoíris
```yaml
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
  display-names:
    - "&c&lCristal Rojo"
    - "&6&lCristal Naranja"
    - "&e&lCristal Amarillo"
    - "&a&lCristal Verde"
    - "&2&lCristal Verde Oscuro"
    - "&b&lCristal Cian"
    - "&9&lCristal Azul Claro"
    - "&1&lCristal Azul"
    - "&5&lCristal Morado"
    - "&d&lCristal Magenta"
    - "&c&lCristal Rosa"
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
```

### 2. Efecto de Fuego
```yaml
fire-crystals:
  enabled: true
  interval: 5
  materials:
    - "RED_STAINED_GLASS_PANE"
    - "ORANGE_STAINED_GLASS_PANE"
    - "YELLOW_STAINED_GLASS_PANE"
    - "RED_STAINED_GLASS_PANE"
  display-names:
    - "&c&l🔥 Fuego"
    - "&6&l🔥 Llamas"
    - "&e&l🔥 Chispas"
    - "&c&l🔥 Fuego"
  lore:
    - "&c&lCristal de Fuego"
    - "&7Efecto de llamas ardientes"
  slots:
    - 19
    - 20
    - 21
    - 22
    - 23
    - 24
    - 25
```

### 3. Pulso Brillante
```yaml
shiny-pulse:
  enabled: true
  interval: 15
  materials:
    - "GLASS_PANE"
    - "WHITE_STAINED_GLASS_PANE"
    - "LIGHT_GRAY_STAINED_GLASS_PANE"
    - "GRAY_STAINED_GLASS_PANE"
  display-names:
    - "&f&lCristal Brillante"
    - "&f&lCristal Blanco"
    - "&7&lCristal Gris Claro"
    - "&8&lCristal Gris"
  lore:
    - "&7Cristal con efecto brillante"
    - "&7Pulso de luz suave"
  slots:
    - 10
    - 11
    - 12
    - 13
    - 14
    - 15
    - 16
```

## Comando Disponible

### `/playerprofile <jugador>`
Abre el GUI de perfil del jugador especificado con animaciones.

## Permisos

- `profilegui.profile.use` - Permite usar el comando `/playerprofile` (por defecto: op)

## Consejos para Crear Animaciones

1. **Velocidad**: 
   - `interval: 5` = Muy rápido (0.25 segundos)
   - `interval: 10` = Rápido (0.5 segundos)
   - `interval: 20` = Normal (1 segundo)
   - `interval: 40` = Lento (2 segundos)

2. **Materiales**: Usa materiales de cristal coloreados para mejores efectos:
   - `RED_STAINED_GLASS_PANE`
   - `BLUE_STAINED_GLASS_PANE`
   - `GREEN_STAINED_GLASS_PANE`
   - etc.

3. **Slots**: Planifica qué slots quieres animar:
   - Slots 0-8: Primera fila
   - Slots 9-17: Segunda fila
   - Slots 18-26: Tercera fila
   - etc.

4. **Colores en texto**: Usa códigos de color:
   - `&c` = Rojo
   - `&6` = Dorado
   - `&e` = Amarillo
   - `&a` = Verde
   - `&b` = Cian
   - `&9` = Azul
   - `&5` = Morado
   - `&d` = Magenta
   - `&f` = Blanco
   - `&7` = Gris
   - `&8` = Gris oscuro

## Solución de Problemas

### Las animaciones no funcionan
1. Verifica que `animations.enabled: true` en config.yml
2. Asegúrate de que la animación específica tenga `enabled: true`
3. Comprueba que los materiales sean válidos
4. Verifica que los slots estén en el rango 0-53

### Las animaciones van muy rápido/lento
Ajusta el parámetro `interval`:
- Valores más bajos = más rápido
- Valores más altos = más lento

### Los materiales no cambian
Verifica que los nombres de los materiales sean correctos y estén en mayúsculas.

¡Disfruta creando tus propias animaciones! 🎨✨
