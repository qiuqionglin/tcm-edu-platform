const { defineConfig } = require('@vue/cli-service')
const proxyTarget = process.env.VUE_APP_PROXY_TARGET || 'http://127.0.0.1:8099'

module.exports = defineConfig({
  transpileDependencies: true,
  publicPath:'./',
  devServer: {
    port: 8085,
    compress:false,
    proxy: {
      // 代理，解决跨域问题
      [process.env.VUE_APP_BASE_API]: {
        target: proxyTarget,
        ws:false,
        changeOrigin: true,
        pathRewrite: {
          ['^' + process.env.VUE_APP_BASE_API]: ''
        }
      },
    }
  }
})
