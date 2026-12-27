if (config.mode === "production" && /[\\/]js[\\/]packages[\\/]/.test(__dirname)) {
    const { EsbuildPlugin } = require("esbuild-loader");

    config.optimization = config.optimization || {};
    config.optimization.minimize = true;
    config.optimization.minimizer = [
        new EsbuildPlugin({
            target: "es2015",
            minify: true
        })
    ];
}
