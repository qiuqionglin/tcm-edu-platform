<template>
  <el-container>
    <!-- 顶部标题栏 -->
    <el-header class="header">
      <el-button class="back" type="text" @click="$router.go(-1)">返回</el-button>
      <div class="headerTitle">考试</div>
    </el-header>

    <el-main>
      <!-- 考试已完成页面  -->
      <div class="resultPage" v-if="this.finished===2">
        <div class="resultCard">
          <h2 class="title"><b>考试已完成</b></h2>
          <p>{{ resultDetails.examName }}</p>

          <div class="resultDetails">
            <p>开始时间：{{ resultDetails.startTime }}</p>
            <p>结束时间：{{ resultDetails.endTime }}</p>
            <p>考试时长：{{ resultDetails.lastingTime }}</p>
          </div>

          <el-button type="primary" plain class="detailsButton" @click="checkDetails">查看考试分析</el-button>
        </div>
      </div>

      <!-- 考试进行中页面  -->
      <div class="resultPage" v-else-if="this.finished===1">
        <div class="resultCard">
          <h2 class="title"><b>考试进行中</b></h2>
          <p>{{ resultDetails.examName }}</p>

          <div class="resultDetails">
            <p>开始时间：{{ resultDetails.startTime }}</p>
            <p>结束时间：{{ resultDetails.endTime }}</p>
            <p>考试时长：{{ resultDetails.lastingTime }}</p>
          </div>

          <el-button type="primary" plain class="detailsButton" @click="checkDetails">查看试卷</el-button>
          <el-button plain class="detailsButton" disabled @click="recycleExam">回收考试</el-button>
        </div>
      </div>

      <!-- 考试未开始页面  -->
      <div class="resultPage" v-else>
        <div class="resultCard">
          <h2 class="title"><b>考试未开始</b></h2>
          <p>{{ resultDetails.examName }}</p>

          <div class="resultDetails">
            <p>开始时间：{{ resultDetails.startTime }}</p>
            <p>结束时间：{{ resultDetails.endTime }}</p>
            <p>考试时长：{{ resultDetails.lastingTime }}</p>
          </div>

          <el-button type="primary" plain class="detailsButton" @click="checkDetails">查看试卷</el-button>
          <el-button plain class="detailsButton" :disabled="this.disableButton" @click="recycleExam">回收考试</el-button>
        </div>
      </div>
    </el-main>
  </el-container>
</template>


<script>
import { getClasses, getExamAllInfo, recycleExam } from '@/api/teacherUser';
import { getExamInfo } from '@/api/teacherUser';

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      examId: parseInt(this.$route.query.examId),
      paperId: parseInt(this.$route.query.paperId),
      finished: parseInt(this.$route.query.finished),
      resultDetails: {
        examName: '',
        startTimeStamp: '',
        endTimeStamp: '',
        startTime: '',
        endTime: '',
        lastingTime: '',
      },
      students: [],
      classes: [],
      disableButton: false,
    };
  },

  methods: {
    /* 获取考试基本信息 */
    async getExamDetails() {
      getExamInfo(this.examId, this.userId).then(res => {
        if (res.data.code === 1) {
          this.resultDetails.examName = res.data.data.examName;
          this.resultDetails.startTimeStamp = res.data.data.startTime;
          this.resultDetails.endTimeStamp = res.data.data.endTime;
          this.resultDetails.startTime = this.formatDateTime(res.data.data.startTime);
          this.resultDetails.endTime = this.formatDateTime(res.data.data.endTime);
          this.resultDetails.lastingTime = this.calculateDuration(res.data.data.startTime, res.data.data.endTime);
        } else {
          this.$message({
            type: 'error',
            message: '获取考试详情失败，请刷新重试或联系管理员'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取考试详情失败，请检查网络或联系管理员'
        });
      });

      // 获取班级列表
      getClasses(this.userId).then(res => {
        if (res.data.code === 1) {
          console.log(res.data.data);
          this.classes = res.data.data.map(item => ({
            classId: item.classId,
          }));
        }
        console.log('classes: ', this.classes);

        const params = {
          examId: this.examId,
          classId: this.classes.map(item => item.classId)
        };
        console.log('params: ', params);

        getExamAllInfo(params).then(res => {
          console.log('res: ', res);
          if (res.data.code === 1) {
            if (res.data.data.length !== 0) {
              this.students = res.data.data.map(item => ({
                studentId: item.studentId
              }));
            }
            console.log('students: ', this.students);
          }
        }).catch(error => {
          console.log(error);
        })

      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取班级列表失败: ' + error.message
        });
      });
    },

    /* 根据时间戳计算考试时间 */
    calculateDuration(startTime, endTime) {
      const start = new Date(startTime);
      const end = new Date(endTime);
      return (end.getTime() - start.getTime()) / 1000 / 60 + "分钟";
    },

    /* 格式化时间戳为可读格式 */
    formatDateTime(timeStamp) {
      const dateTime = new Date(timeStamp);
      return `${dateTime.getFullYear()}-${String(dateTime.getMonth() + 1).padStart(2, '0')}-${String(dateTime.getDate()).padStart(2, '0')} ${String(dateTime.getHours()).padStart(2, '0')}:${String(dateTime.getMinutes()).padStart(2, '0')}:${String(dateTime.getSeconds()).padStart(2, '0')}`;
    },

    /* 查看考试详情 */
    checkDetails() {
      const route = this.finished === 2 ? 'exam_analyse' : 'view_paper';
      const resolvedRoute = this.$router.resolve({
        name: route,
        query: {
          examId: this.examId,
          paperId: this.paperId,
          userId: this.userId,
          examName: this.resultDetails.examName,
        }
      });
      const target = this.finished === 2 ? '_self' : '_blank';
      window.open(resolvedRoute.href, target);
    },

    /* 回收考试 */
    recycleExam() {
      this.$confirm('此操作会将该考试存入草稿箱，是否确认回收?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.disableButton = true;

        // 将当前考试状态改为未发布存入草稿箱
        recycleExam(this.examId).then(res => {
          console.log('res:', res);
          if (res.data.code === 1) {
            this.$message({
              type: 'success',
              message: '考试回收成功，请等待跳转页面...'
            });
            setTimeout(() => {
              this.$router.go(-1);
            }, 1000);
          } else {
            this.$message({
              type: 'error',
              message: '考试回收失败，请联系管理员'
            });
          }
        }).catch((error) => {
          console.log(error);
          this.$message({
            type: 'error',
            message: '出错了，请联系管理员'
          });
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消'
        });
      });
    },

  },

  created() {
    this.getExamDetails();
  }
};
</script>

<style scoped>
.header {
  background-color: #333a56;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 10px;
}

.back {
  position: fixed;
  left: 40px;
  color: #FFFFFF;
}

.headerTitle {
  font-size: 18px;
  font-weight: bold;
}

.resultPage {
  display: flex;
  justify-content: center;
  align-items: center;
  height: calc(100vh - 118px); /* 减去标题栏的高度 */
  background-image: url('//mooc1.chaoxing.com/exam-ans/mooc2/images/result_img.png');
  background-size: 30%;
  background-position: bottom right;
  background-repeat: no-repeat;
}

.resultCard {
  background-color: #fff;
  border-radius: 10px;
  padding: 40px 60px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  text-align: center;
  wIdth:350px;
}

.title {
  font-size: 28px;
  color: #E99D42;
  margin-bottom: 10px;
}

.score {
  font-size: 24px;
  color: #666;
  margin-bottom: 20px;
}

.resultDetails {
  text-align: left;
  background-color: #f7f9fc;
  padding: 15px;
  border-radius: 5px;
  font-size: 14px;
  color: #333;
  margin-bottom: 20px;
}

.el-button.is-plain:focus {
  border: 1px solId #E99D42;
  color: #E99D42;
}

.el-button.is-plain:hover {
  border: 1px solId rgba(233, 157, 66, 0.75);
  color: rgba(233, 157, 66, 0.75);
}

.el-button.is-plain:active {
  border: 1px solId #E99D42;
  color: #E99D42;
}

.el-button--primary.is-plain.detailsButton,
.el-button--primary.is-plain:focus {
  border: 1px solId #E99D42;
  background-color: #E99D42;
  color: #FFF;
}

.el-button--primary.is-plain:hover {
  border: 1px solId rgba(233, 157, 66, 0.75);
  background-color: rgba(233, 157, 66, 0.75);
  color: #FFFFFF;
}

.el-button--primary.is-plain:active {
  border: 1px solId #E99D42;
  background-color: #E99D42;
  color: #FFFFFF;
}
</style>
