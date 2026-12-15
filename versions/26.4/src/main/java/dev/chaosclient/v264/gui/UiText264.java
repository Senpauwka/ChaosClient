package dev.chaosclient.v264.gui;

import dev.chaosclient.v264.config.ClientConfig264;

public final class UiText264 {
    private UiText264() {}

    public static String text(String key) {
        boolean ru = "RU".equals(ClientConfig264.uiLanguage());
        return switch (key) {
            case "title" -> "CHAOS CLIENT";
            case "subtitle" -> "26.4  /  MULTI-VERSION CLIENT";
            case "category_label" -> ru ? "РАЗДЕЛ: " : "CATEGORY: ";
            case "category.combat" -> ru ? "Бой" : "Combat";
            case "category.movement" -> ru ? "Движение" : "Movement";
            case "category.world" -> ru ? "Мир" : "World";
            case "category.player" -> ru ? "Игрок" : "Player";
            case "category.trolling" -> ru ? "Троллинг" : "Trolling";
            case "state.on" -> ru ? "ВКЛ" : "ON";
            case "state.off" -> ru ? "ВЫКЛ" : "OFF";
            case "close" -> ru ? "Закрыть" : "Close";
            case "back" -> ru ? "Назад" : "Back";
            case "module_settings" -> ru ? "Настройки модулей" : "Module settings";
            case "open_close" -> ru ? "Right Shift: открыть/закрыть" : "Right Shift: open/close";
            case "nothing" -> ru ? "Здесь пока пусто." : "Nothing here yet.";
            case "settings_title" -> ru ? "НАСТРОЙКИ КЛИЕНТА" : "CLIENT SETTINGS";
            case "module_settings_title" -> ru ? "НАСТРОЙКИ МОДУЛЕЙ" : "MODULE SETTINGS";
            case "inventory_movement" -> ru ? "ДВИЖЕНИЕ В ИНВЕНТАРЕ" : "INVENTORY MOVEMENT";
            case "momentum_roll" -> ru ? "ИМПУЛЬСНЫЙ РЫВОК" : "MOMENTUM ROLL";
            case "wall_cling" -> ru ? "СЦЕПЛЕНИЕ СО СТЕНОЙ" : "WALL CLING";
            case "invmove" -> ru ? "Движение в интерфейсах" : "Inventory movement";
            case "sneak_mode" -> ru ? "Режим приседания" : "Sneak mode";
            case "modded_screens" -> ru ? "Сторонние экраны" : "Allow modded screens";
            case "text_guard" -> ru ? "Защита текстовых полей" : "Text field guard";
            case "background_tint" -> ru ? "Скрыть затемнение фона" : "Hide background tint";
            case "roll_distance" -> ru ? "Дистанция рывка" : "Roll distance";
            case "roll_cooldown" -> ru ? "Перезарядка рывка" : "Roll cooldown";
            case "wall_repulsion" -> ru ? "Отталкивание от стены" : "Wall repulsion";
            case "saved" -> ru ? "Изменения сохраняются автоматически." : "Changes are saved automatically.";
            case "map.title" -> ru ? "КАРТА МИРА" : "WORLD MAP";
            case "map.zoom" -> ru ? "Масштаб: " : "Zoom: ";
            case "map.blocks_per_pixel" -> ru ? " блоков/пиксель" : " blocks/pixel";
            case "map.scroll" -> ru ? "Колесо: масштаб • Перетаскивание: перемещение • Стрелки: шаг • Home: центр" : "Scroll: zoom • Drag: pan • Arrows: step • Home: center";
            case "map.waypoint_add" -> ru ? "Insert — добавить метку" : "Insert — add waypoint";
            case "map.waypoint_remove" -> ru ? "Delete — удалить ближайшую метку (64 блока)" : "Delete — remove nearest waypoint (64 blocks)";
            case "map.waypoints" -> ru ? "Метки: " : "Waypoints: ";
            case "map.waypoint" -> ru ? "Метка" : "Waypoint";
            case "map.close" -> ru ? "F8 / ESC — закрыть" : "F8 / ESC — close";
            case "tracker.title" -> ru ? "КОНТЕЙНЕРЫ В РАДИУСЕ" : "CONTAINERS NEARBY";
            case "tracker.new" -> ru ? "Новые" : "New";
            case "tracker.opened" -> ru ? "Открытые" : "Opened";
            case "tracker.changed" -> ru ? "Заменённые" : "Replaced";
            case "tracker.unknown" -> ru ? "Неизвестно" : "Unknown";
            case "tracker.ender" -> ru ? "Эндер-сундуки" : "Ender chests";
            case "language" -> ru ? "Язык интерфейса" : "UI language";
            case "theme" -> ru ? "Цветовая тема" : "Color theme";
            case "theme.red" -> ru ? "Чёрный / красный" : "Black / Red";
            case "theme.purple" -> ru ? "Чёрный / фиолетовый" : "Black / Purple";
            case "theme.blue" -> ru ? "Чёрный / синий" : "Black / Blue";
            case "sneak.OFF" -> ru ? "Выкл." : "Off";
            case "sneak.MAINTAIN" -> ru ? "Поддерживать приседание" : "Maintain sneak";
            default -> key;
        };
    }

    public static String moduleDescription(String moduleName) {
        boolean ru = "RU".equals(ClientConfig264.uiLanguage());
        return switch (moduleName) {
            case "Coordinates" -> ru ? "Показывает координаты игрока." : "Displays player coordinates.";
            case "Direction" -> ru ? "Показывает направление взгляда." : "Displays the facing direction.";
            case "Freecam" -> ru ? "Свободная камера без перемещения игрока." : "Detached camera; player stays in place.";
            case "InvMove" -> ru ? "Позволяет двигаться при открытых интерфейсах." : "Move while supported screens are open.";
            case "AutoSprint" -> ru ? "Автоматический бег при движении вперёд." : "Automatically sprint while moving forward.";
            case "AutoJump" -> ru ? "Автоматический прыжок при движении вперёд." : "Automatically jump while moving forward.";
            case "AutoTool" -> ru ? "Выбирает подходящий быстрый инструмент." : "Selects the fastest correct mining tool.";
            case "AutoShield" -> ru ? "Поднимает щит при угрозе перед игроком." : "Raises a shield when a threat faces you.";
            case "ProjectileAim" -> ru ? "Учитывает движение цели и баллистику." : "Leads moving targets using projectile motion.";
            case "TriggerBot" -> ru ? "Атакует видимую цель в узком секторе." : "Attacks visible targets inside a narrow cone.";
            case "WaterWalk" -> ru ? "Поднимает игрока к поверхности воды." : "Keeps the player moving across the water surface.";
            case "WallCling" -> ru ? "Позволяет цепляться и карабкаться по стенам." : "Cling to walls and climb while holding jump.";
            case "MomentumRoll" -> ru ? "Направленный рывок с настройкой дистанции." : "Directional burst with adjustable distance.";
            case "ChatMacro" -> ru ? "Отправляет заранее подготовленные фразы." : "Sends predefined plain-text chat lines.";
            case "Scaffold" -> ru ? "Ставит блоки под ногами при движении." : "Places blocks below your feet while moving.";
            case "ShulkerPeek" -> ru ? "Показывает содержимое шалкера." : "Previews shulker-box contents.";
            case "ContainerTracker" -> ru ? "Отслеживает известную историю контейнеров." : "Tracks locally observed container history.";
            case "Minimap" -> ru ? "Показывает мини-карту местности." : "Displays the local minimap.";
            default -> "";
        };
    }
}
