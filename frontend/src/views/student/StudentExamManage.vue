<template>
  <el-main>
    <div class="main-content" v-if ="isLoad">
      <div class="header">
        <h2>筛选</h2>
        <div class="radio-group">
          <div class="radio-option">
            <input type="radio" id="all" name="group-radio" @change="changeStatus('all')" checked />
            <label for="all" class="custom-radio">
              <span class="label-text">全部</span>
            </label>
          </div>
          <div class="radio-option">
            <input type="radio" id="completed" name="group-radio" @change="changeStatus('completed')" />
            <label for="completed" class="custom-radio">
              <span class="label-text">已完成</span>
            </label>
          </div>
          <div class="radio-option">
            <input type="radio" id="incomplete" name="group-radio" @change="changeStatus('incomplete')" />
            <label for="incomplete" class="custom-radio">
              <span class="label-text">未完成</span>
            </label>
          </div>
        </div>
      </div>

      <div class="task-list">
        <el-card v-for="task in filteredTasks" :key="task.examId" class="task-card" style="cursor: pointer;">
          <div class="task-content" @click="viewTask($event,task)">
            <div class="icon">
              <div v-if="task.status === '已完成'" class="task-icon-complete">考试</div>
              <div v-else-if="task.status === '未完成'" class="task-icon-incomplete">考试</div>
            </div>
            <div class="task-info">
              <div class="task-title">{{ task.examName }}</div>
              <div class="task-status">
                <span style="color: darkgrey; font-size: 13px">{{ task.status }}</span>
                <el-link
                    v-if="task.status === '已完成'"
                    class="analysis-link"
                    style="margin-left: 30px"
                    @click="handleClick(task.examId, task.examName)"
                >
                  <i>
                    <img src="../../assets/insight.png" style="width: 16%; margin-top: 7px" />
                  </i>
                  智能分析
                </el-link>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-size="this.pageSize"
          layout="prev, pager, next"
          :total="this.totalTasks"
          class="pagination"
      ></el-pagination>
    </div>
  </el-main>
</template>

<script>
import {getCompletedDetails, getExamList} from "@/api/studentUser";

export default {
  data() {
    return {
      isLoad: false,
      filter: 'all', // 初始筛选条件
      currentPage: 1,
      pageSize: 5,
      allTasks: [],
      totalTasks: 0, // 从后端获取的任务总数
      submittedTime: null,
    };
  },
  computed: {
    // 计算筛选后的任务数据
    filteredTasks() {
      let filtered = this.allTasks;

      // 根据筛选条件过滤
      if (this.filter === 'completed') {
        filtered = this.allTasks.filter(task => task.status === '已完成');
      } else if (this.filter === 'incomplete') {
        filtered = this.allTasks.filter(task => task.status === '未完成');
      }

      // 进行分页
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return filtered.slice(start, end);
    }
  },
  watch: {
    // 监听筛选条件变化，重新计算总任务数
    filter() {
      this.updateTotalTasks(); // 过滤条件变化时更新任务总数
      this.currentPage = 1; // 重置分页为第一页
    },
    // 监听 allTasks 变化，重新计算总任务数
    allTasks: {
      handler() {
        this.updateTotalTasks(); // allTasks 变化时更新任务总数
      },
      deep: true // 深度监听数组变化
    }
  },
  methods: {
    async fetchTasks() {
      try {
        const response = await getExamList(this.$store.state.userId);
        if (response.data.code !== 1) {
          this.$message.error(response.data.msg);
        } else {
          this.allTasks = response.data.data;
          this.totalTasks = response.data.data.length;
          this.isLoad = true;
        }
      } catch (error) {
        console.error("Error fetching tasks:", error);
      }
    },
    updateTotalTasks() {
      let filtered = this.allTasks;

      // 根据筛选条件过滤任务
      if (this.filter === "completed") {
        filtered = this.allTasks.filter((task) => task.status === "已完成");
      } else if (this.filter === "incomplete") {
        filtered = this.allTasks.filter((task) => task.status === "未完成");
      }

      this.totalTasks = filtered.length; // 更新总任务数
    },
    async handleClick(examId, examName) {
      try {
        // 请求后端接口，传递 examId 获取考试详情
        const response = await getCompletedDetails(this.$store.state.userId, examId);
        if(response.data.code === 1){
          // 将后端返回的数据填充到 resultDetails
          const data = response.data.data;
          this.submittedTime=data.submittedTime;
          if(this.submittedTime ==="未提交答案"){
            this.$message.error("未参加考试，无法查看分析报告");
          }else{
            await this.$router.push({
              name: "examanalysis",
              query: {ExamId: examId, ExamName: examName} // 传递ExamID到新页面
            });
          }
        }
        else {
          this.$message.error(response.data.msg);
        }
      } catch (error) {
        console.error("Error fetching exam details:", error);
      }
    },
    viewTask(event, task) {
      if (event.target.closest(".analysis-link")) return;
      const routeName = task.status === "已完成" ? 'check_paper' : 'attend_exam';
      // 传递 ExamID 作为查询参数
      this.$router.push({
        name: routeName,
        query: {ExamId: task.examId} // 传递ExamID到新页面
      });
    },
    changeStatus(value) {
      this.filter = value;
      this.currentPage = 1; // 重置分页到第一页
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.currentPage = 1;
    },
    handleCurrentChange(page) {
      this.currentPage = page;
    }
  },
  async mounted() {
    await this.fetchTasks(); // 初次加载时获取任务数据
  }
};
</script>


<style scoped>
.main-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

h2 {
  font-size: 15px;
  color: darkgrey;
}

.header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}


.task-list {
  display: flex;
  flex-direction: column;
  width: 100%;
}

.task-card {
  margin-bottom: 0px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.task-card:hover {
  background-color: rgba(230, 247, 255, 0.32);
}

.pagination {
  align-self: center;
  margin-top: 20px;
}

.radio-group {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-left: 20px;
}

.radio-option {
  display: inline-flex;
  align-items: center;
  position: relative;
}

/* 隐藏原生单选按钮 */
.radio-option input[type="radio"] {
  display: none;
}

/* 自定义的单选按钮外观 */
.custom-radio {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  margin-right: 10px;
  position: relative;
  padding-left: 24px; /* 给文本添加一定的间距 */
}

/* 圆圈边框 */
.custom-radio::before {
  content: "";
  display: inline-block;
  width: 14px;
  height: 14px;
  border: 2px solid #dcdfe6;
  border-radius: 50%;
  position: absolute;
  left: 0;
  top: 2px;
  box-sizing: border-box;
  transition: border-color 0.3s;
}

/* 选中状态的蓝色小圆点，保留灰色边框 */
.radio-option input[type="radio"]:checked + .custom-radio::after {
  content: "";
  position: absolute;
  top: 6px; /* 相对于外圈垂直居中 */
  left: 4px; /* 相对于外圈水平居中 */
  width: 6px;
  height: 6px;
  background-color: #409eff;
  border-radius: 50%;
}

.label-text {
  font-size: 14px;
  color: #333;
}

.icon {
  margin-right: 10px; /* 控制图标与内容的间距 */
}

.task-icon-complete {
  width: 45px; /* 图标的宽度，可以根据需要调整 */
  height: 45px; /* 图标的高度，可以根据需要调整 */
  border-radius: 5px;
  background-color: #d1d1d1; /* 图标背景色，可以根据需要调整 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
}


.task-icon-incomplete {
  width: 45px; /* 图标的宽度，可以根据需要调整 */
  height: 45px; /* 图标的高度，可以根据需要调整 */
  border-radius: 5px;
  background-color: #0e88e8; /* 图标背景色，可以根据需要调整 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
}

.task-content {
  display: flex;
  align-items: center;
}

.task-info {
  margin-left: 5px;
  display: flex;
  flex-direction: column;
}

.analysis-link {
  font-size: 14px;
  color: #409eff;
}

.task-status {
  display: inline-flex;
  align-items: center;
  gap: 5px; /* 控制“已完成/未完成”与“智能分析”的间距 */
}
</style>
