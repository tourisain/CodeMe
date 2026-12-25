# CodeMe release rules.
# Minification is intentionally disabled for the first signed release so the
# liquid-glass runtime shaders are shipped exactly as the library expects them.
-keep class com.kyant.backdrop.** { *; }
-keep class com.kyant.shapes.** { *; }
