<template>

  <el-menu :default-active="activeMenu" class="el-menu-vertical-demo"  @open="handleOpen" @close="handleClose" router>
    <!-- 名医问答（教师学生都可见） -->
    <el-menu-item v-if="userRole === '1' || userRole === '0'" index="/doctor_aq">
      <i class="el-icon-chat-line-round"></i>
      <span slot="title">名医问答</span>
    </el-menu-item>
    <!-- 仅学生可见 -->
    <el-menu-item v-if="userRole === '0' " index="/student_exam_manage">
      <i class="el-icon-edit"></i>
      <span slot="title">考试管理</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '0'" index="/question_test">
      <i class="el-icon-edit-outline"></i>
      <span slot="title">题库训练</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '0'" index="/wrong_questions">
      <i class="el-icon-notebook-2"></i>
      <span slot="title">错题集</span>
    </el-menu-item>

    <!-- 仅教师可见 -->
    <el-menu-item v-if="userRole === '1'" index="/teacher_exam_manage">
      <i class="el-icon-edit"></i>
      <span slot="title">考试管理</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '1'" index="/paper_manage">
      <i class="el-icon-notebook-2"></i>
      <span slot="title">试卷管理</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '1'" index="/question_manage">
      <i class="el-icon-edit-outline"></i>
      <span slot="title">题目管理</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '1'" index="/statistic_analyse">
      <i class="el-icon-notebook-2"></i>
      <span slot="title">统计分析</span>
    </el-menu-item>

    <!-- 仅教务人员可见 -->
    <el-menu-item v-if="userRole === '2'" index="/question_bank_manage">
      <i class="el-icon-edit"></i>
      <span slot="title">题库管理</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '2'" index="/class_manage">
      <i class="el-icon-edit-outline"></i>
      <span slot="title">班级管理</span>
    </el-menu-item>
    <el-menu-item v-if="userRole === '2'" index="/account_manage">
      <i class="el-icon-notebook-2"></i>
      <span slot="title">账号管理</span>
    </el-menu-item>
  </el-menu>
</template>

<script>
export default {
  computed: {
    userRole() {
      return this.$store.getters.getRole;  // 获取角色
    },
    activeMenu() {
      // 获取当前路由路径的前缀部分，确保正确匹配菜单项
      const path = this.$route.path;
      // 根据路径选择菜单项的匹配规则
      if (path.startsWith('/studentPage')||path.startsWith('/class_manage')) {
        return '/class_manage';  // 班级管理
      } else if (path.startsWith('/questionBankList')||path.startsWith('/question_test')) {
        return '/question_test';  // 题库训练
      } else if (path.startsWith('/student_exam_manage')||path.startsWith('/examanalysis')||path.startsWith('/completedpaper')||path.startsWith('/incompletedpaper')) {
        return '/student_exam_manage';
      } else
        return path;  // 默认不选中任何菜单项
    }
  },
  methods: {
    handleOpen(key, keyPath) {
      console.log(key, keyPath);
    },
    handleClose(key, keyPath) {
      console.log(key, keyPath);
    }
  },
  mounted() {
    this.$store.dispatch('fetchUserRole').then(() => {
      console.log("User role loaded:", this.$store.getters.getRole);  // 查看角色
    });
  }
}
</script>

<style scoped>
/* 让所有菜单项使用宋体 */
.el-menu, .el-menu-item, .el-menu-item span {
  font-family: 'SimSun', serif;  /* 宋体 */
}

/* 设置选中项的字体颜色和图标颜色 */
.el-menu-item.is-active {
  color: #641013 !important; /* 暗红色 */
  font-weight: 700;
  font-size: 20px;
}

.el-menu-item.is-active i {
  color: #641013 !important; /* 暗红色 */
  font-weight: 700;
  font-size: 20px;
}

/* 设置未选中项的字体和图标为灰色 */
.el-menu-item:not(.is-active) {
  color: #808080; /* 灰色 */
  font-weight: 400;
  font-size: 16px;
}

.el-menu-item:not(.is-active) i {
  color: #808080; /* 灰色 */
  font-weight: 400;
  font-size: 16px;
}
</style>