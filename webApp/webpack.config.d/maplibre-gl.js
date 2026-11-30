// Workaround: maplibre-gl 6.x solo exporta la condición "import" (ESM-only),
// pero el JS generado por Kotlin lo importa con "require".
config.resolve = config.resolve || {};
config.resolve.conditionNames = ["import", "..."];