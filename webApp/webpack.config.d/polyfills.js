// os-browserify provee os.tmpdir() y otras APIs de Node en el browser (lo necesita okio/coil)
config.resolve = config.resolve || {};
config.resolve.fallback = Object.assign(config.resolve.fallback || {}, {
    "os": require.resolve("os-browserify/browser"),
    "path": false
});

// Fix: maplibre-gl usa exports condicionales que no incluyen "module-sync" ni "module".
// Sobrescribimos conditionNames para eliminarlos y dejar solo los que maplibre-gl entiende.
config.resolve.conditionNames = ["browser", "import", "require", "default", "webpack", "development"];

// skiko.mjs usa top-level await para inicializar el WebAssembly.
config.experiments = config.experiments || {};
config.experiments.topLevelAwait = true;