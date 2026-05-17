<template>
    <el-container class="container" style="height: 100vh; overflow: hidden;">
      <el-header height="72px">
        <header-component></header-component>
      </el-header>
      <el-container>
        <el-aside width="15%">
          <aside-component></aside-component>
        </el-aside>
        <router-view :key="$route.path"></router-view>
      </el-container>
    </el-container>
</template>

<script>
import AsideComponent from '../components/AsideComponent.vue'
import HeaderComponent from '../components/HeaderComponent.vue'

export default {
    name: 'VueLayout',
    components: { AsideComponent, HeaderComponent },
    data() {
      return {}
    },
    methods: {

    }
}
</script>

<style></style>