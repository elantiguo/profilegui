# 📋 Numeración de Slots del Menú del Perfil

## 🎯 Inventario de 54 Slots (6 filas x 9 columnas)

```
┌─────────────────────────────────────────────────────────────────┐
│  Fila 1 (Slots 0-8)                                             │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │
│  │  0  │  1  │  2  │  3  │  4  │  5  │  6  │  7  │  8  │        │
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┘        │
├─────────────────────────────────────────────────────────────────┤
│  Fila 2 (Slots 9-17)                                            │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │
│  │  9  │ 10  │ 11  │ 12  │ 13  │ 14  │ 15  │ 16  │ 17  │        │
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┘        │
├─────────────────────────────────────────────────────────────────┤
│  Fila 3 (Slots 18-26) - CENTRO DEL MENÚ                        │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │
│  │ 18  │ 19  │ 20  │ 21  │ 22  │ 23  │ 24  │ 25  │ 26  │        │
│  │     │     │     │     │ 👤  │     │     │     │     │        │
│  │     │     │     │     │HEAD │     │     │     │     │        │
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┘        │
├─────────────────────────────────────────────────────────────────┤
│  Fila 4 (Slots 27-35)                                           │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │
│  │ 27  │ 28  │ 29  │ 30  │ 31  │ 32  │ 33  │ 34  │ 35  │        │
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┘        │
├─────────────────────────────────────────────────────────────────┤
│  Fila 5 (Slots 36-44)                                           │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │
│  │ 36  │ 37  │ 38  │ 39  │ 40  │ 41  │ 42  │ 43  │ 44  │        │
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┘        │
├─────────────────────────────────────────────────────────────────┤
│  Fila 6 (Slots 45-53)                                           │
│  ┌─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┬─────┐        │
│  │ 45  │ 46  │ 47  │ 48  │ 49  │ 50  │ 51  │ 52  │ 53  │        │
│  └─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┴─────┘        │
└─────────────────────────────────────────────────────────────────┘
```

## 🎯 Slots Configurados Actualmente

### 📊 Información Básica (Fila 3 - Centro)
- **Slot 19**: Health (Vida)
- **Slot 20**: Food (Comida)  
- **Slot 21**: Experience (Experiencia)
- **Slot 22**: 👤 **Player Head** (Cabeza del jugador - CENTRO)
- **Slot 23**: World (Mundo)
- **Slot 24**: Gamemode (Modo de juego)
- **Slot 25**: Balance (Balance económico)

### 📈 Estadísticas (Fila 4)
- **Slot 28**: Player Kills (Muertes de jugadores)
- **Slot 29**: Deaths (Muertes)
- **Slot 30**: Mob Kills (Muertes de mobs)
- **Slot 31**: Animals Bred (Animales criados)
- **Slot 32**: Fish Caught (Peces pescados)

### 🌍 Información del Mundo (Fila 5)
- **Slot 33**: Location (Ubicación)
- **Slot 34**: Time Played (Tiempo jugado)
- **Slot 35**: Current Time (Tiempo actual)
- **Slot 36**: Weather (Clima)

## 🎨 Slots de Animación (Solo Fondo)

### 🌈 Animación Rainbow Crystals
- **Slots**: 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 50, 51, 52, 53

### ✨ Animación Shiny Crystals  
- **Slots**: 0, 1, 2, 3, 4, 5, 6, 7, 8

### 🔥 Animación Fire Crystals
- **Slots**: 9, 17, 18, 26, 27, 35, 36

## 📝 Cómo Usar

Para configurar un slot específico en `config.yml`:

```yaml
profile-gui:
  slots:
    0:  # Slot 0 (esquina superior izquierda)
      titulo: "&c&lMi Título"
      lore:
        - "&7Mi línea de lore"
      item: "DIAMOND_SWORD"
      enabled: true
    
    22:  # Slot 22 (centro - cabeza del jugador)
      titulo: "&6&lPlayer Head"
      lore:
        - "&7Cabeza del jugador"
      item: "PLAYER_HEAD"
      enabled: true
```

## 🎯 Consejos de Diseño

1. **Centro (Slot 22)**: Siempre reservado para la cabeza del jugador
2. **Fila 3**: Ideal para información básica del jugador
3. **Fila 4**: Perfecta para estadísticas
4. **Fila 5**: Ideal para información del mundo
5. **Bordes**: Usar para animaciones decorativas
6. **Esquinas**: Buenos para elementos especiales

## 🛡️ Protecciones

- **Slots de Contenido**: No se animan (19-25, 28-36, 22)
- **Slots de Fondo**: Se animan libremente (0-8, 9, 17-18, 26-27, 35-36, 44-53)
- **Validación**: Todos los slots se validan automáticamente

