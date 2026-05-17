<template>
  <el-main>
    <div class="mainContent">
      <div class="header">
        <div class="filter">
          <h2>筛选</h2>
          <div class="radioGroup">
            <div class="radioOption">
              <input type="radio" id="all" name="groupRadio" @change="changeStatus('all')" checked />
              <label for="all" class="customRadio">
                <span class="labelText">全部</span>
              </label>
            </div>
            <div class="radioOption">
              <input type="radio" id="completed" name="groupRadio" @change="changeStatus('completed')" />
              <label for="completed" class="customRadio">
                <span class="labelText">已完成</span>
              </label>
            </div>
            <div class="radioOption">
              <input type="radio" id="incomplete" name="groupRadio" @change="changeStatus('incomplete')" />
              <label for="incomplete" class="customRadio">
                <span class="labelText">未完成</span>
              </label>
            </div>
          </div>
        </div>
        <div class="buttons">
         <el-button type="warning" icon="el-icon-plus" @click="createNewExam">创建考试</el-button>
         <el-button @click="toDraftBox">草稿箱</el-button>
        </div>
      </div>

      <div class="taskList">
        <el-card v-for="exam in filteredExams" :key="exam.examId" class="taskCard" style="cursor: pointer;">
          <div class="taskContent" @click="viewTask($event, exam)">
            <div class="icon">
              <div v-if="exam.finished===2" class="taskIconComplete">考试</div>
              <div v-else-if="exam.finished===1" class="taskIconDoing">考试</div>
              <div v-else class="taskIconIncomplete">考试</div>
            </div>
            <div class="taskInfo">
              <div class="taskTitle">{{ exam.examName }}</div>
              <div class="taskStatus">
                <span style="color: darkgrey; font-size: 13px">
                  {{
                    exam.finished === 2 ? '已完成' :
                    exam.finished === 1 ? '未完成' :
                    exam.finished === 0 ? '未开始' : ''
                  }}
                </span>
                <el-link class="analysisLink"
                    v-if="exam.finished === 2"
                    :href="$router.resolve({
                      name: 'exam_analyse',
                      query: {
                        examId: exam.examId,
                        examName: exam.examName,
                        paperId: exam.paperId
                      }
                    }).href"
                    style="margin-left: 30px"
                    @click.stop>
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

      <!-- 数据条数和分页 -->
      <div class="footer">
        <span style="font-size: 12px">共 {{ total }} 条数据</span>
        <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            @current-change="handlePageChange"
        ></el-pagination>
      </div>
    </div>

    <!-- 预定考试弹窗 -->
    <el-dialog title="预定考试" :visible.sync="showDialog" width="30%" style="font-weight: 700">
      <el-form :model="currentExam" :rules="rules" ref="examForm" label-width="100px">
        <el-form-item label="考试名称" prop="examName">
          <el-input v-model="currentExam.examName"></el-input>
        </el-form-item>
        <el-form-item label="试卷" prop="paperId">
          <el-select v-model="currentExam.paperId" placeholder="请选择试卷">
            <el-option
              v-for="(p, index) in papers"
              :key="index"
              :label="p.paperName"
              :value="p.paperId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="selectedClasses">
          <el-select
              v-model="currentExam.selectedClasses" multiple placeholder="请选择班级">
            <el-option
              v-for="(c, index) in classes"
              :key="index"
              :label="c.className"
              :value="c.classId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="学生">
          <el-select v-model="currentExam.selectedStudents" multiple placeholder="请选择学生">
            <el-option
              v-for="(s, index) in students"
              :key="index"
              :label="s.studentName"
              :value="s.studentId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-input v-model="currentExam.startDate" type="date"></el-input>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-input v-model="currentExam.startTime" type="time"></el-input>
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-input v-model="currentExam.endDate" type="date"></el-input>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-input v-model="currentExam.endTime" type="time"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialogFooter">
        <el-button type="primary" @click="confirmPublish" :disabled="this.disableButtons" style="width: 100%">发布考试</el-button>
      </div>
      <div slot="footer" class="dialogFooter">
        <el-button @click="saveDraft($event, currentExam)" :disabled="this.disableButtons" style="width: 100%">存入草稿</el-button>
      </div>
    </el-dialog>
  </el-main>
</template>

<script>
import { createNewExam } from "@/api/teacherUser";
import { getAllExams } from "@/api/teacherUser";
import { getPapers } from "@/api/teacherUser";
import { getClasses } from "@/api/teacherUser";
import { getStudents } from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      exams: [],
      papers: [],
      classes: [],
      students: [],
      currentExam: {
        examId: null,
        paperId: null,
        examName: '',
        creatorTeacherId: '',
        creationDate: '',
        startDate: '',
        startTime: '',
        endDate: '',
        endTime: '',
        status: null,
        selectedClasses: [],
        selectedStudents: [],
        finished: null
      },
      draftList: [
        {
          examName: '',
          selectedClasses: [{
            classId: ''
          }],
          selectedStudents: [{
            studentId: ''
          }],
        }
      ],
      filter: 'all',  // 初始筛选条件
      currentPage: 1,
      pageSize: 5,
      showDialog: false,
      isEditing: false,
      disableButtons: false,
      rules: { // 验证规则
        examName: [
          { required: true, message: '请输入考试名称', trigger: 'blur' }
        ],
        paperId: [
          { required: true, message: '请选择试卷', trigger: 'blur' }
        ],
        startDate: [
          { required: true, message: '请选择考试开始日期', trigger: 'blur' },
          { validator: this.validateExamTime, trigger: ['blur', 'change'] }
        ],
        startTime: [
          { required: true, message: '请选择考试开始时间', trigger: 'blur' },
          { validator: this.validateExamTime, trigger: ['blur', 'change'] }
        ],
        endDate: [
          { required: true, message: '请选择考试结束日期', trigger: 'blur' },
          { validator: this.validateExamTime, trigger: ['blur', 'change'] }
        ],
        endTime: [
          { required: true, message: '请选择考试结束时间', trigger: 'blur' },
          { validator: this.validateExamTime, trigger: ['blur', 'change'] }
        ],
      }
    };
  },

  computed: {
    /* 计算筛选后的任务数据 */
    filteredExams() {
      let filtered = this.exams.slice().reverse();
      // 根据筛选条件过滤
      if (this.filter === 'completed') {
        filtered = this.exams.filter(exam => exam.finished === 2).reverse();
      } else if (this.filter === 'incomplete') {
        filtered = this.exams.filter(exam => exam.finished !== 2).reverse();
      }

      // 自定义排序函数
      filtered.sort((a, b) => {
        if (a.finished === b.finished) return 0;
        if (a.finished === 0) return -1;
        if (b.finished === 0) return 1;
        if (a.finished === 1) return -1;
        if (b.finished === 1) return 1;
        return 0;
      });

      // 进行分页
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return filtered.slice(start, end);
    },

    /* 计算数据条数 */
    total() {
      return this.filteredExams.length;
    }
  },

  methods: {
    /* 获取所有考试 */
    async getAllExams() {
      getAllExams(this.userId).then(res => {
        if (res.data.code === 1) {
          this.exams = res.data.data.map(item => {
            // 根据当前时间实时计算考试状态
            const now = new Date();
            let finished;
            if (now > new Date(item.endTime)) {
              finished = 2;
            } else if (new Date(item.startTime) <= now && now <= new Date(item.endTime)) {
              finished = 1;
            } else if (now < new Date(item.startTime)) {
              finished = 0;
            }
            return {
              examId: item.examId,
              paperId: item.paperId,
              examName: item.examName,
              creatorTeacherId: item.creatorTeacherId,
              creationDate: item.creationDate,
              startTime: item.startTime,
              endTime: item.endTime,
              status: item.status,
              finished: finished,
            };
          });
        } else {
          this.$message({
            type: 'error',
            message: '获取考试列表失败'
          });
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取考试列表失败: ' + error.message
        });
      });
    },

    /* 获取创建考试所需信息 */
    async getAllNeed() {
      // 获取试卷列表
      getPapers(this.userId).then(res => {
        if (res.data.code === 1) {
          console.log(res.data.data);
          this.papers = res.data.data.map(item => ({
            creationTime: item.creationTime,
            creatorId: item.creatorId,
            paperId: item.paperId,
            paperName: item.paperName,
            totalScore: item.totalScore
          }));
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取试卷列表失败: ' + error.message
        });
      });

      // 获取班级列表
      getClasses(this.userId).then(res => {
        console.log('classes:', res);
        if (res.data.code === 1) {
          console.log(res.data.data);
          this.classes = res.data.data.map(item => ({
            classId: item.classId,
            className: item.className,
            teacherId: item.teacherId,
            semester: item.semester,
            subject: item.subject,
            teacherName: item.teacherName
          }));
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取班级列表失败: ' + error.message
        });
      });

      // 获取学生列表
      getStudents(this.userId).then(res => {
        if (res.data.code === 1) {
          console.log('students:', res);
          this.students = res.data.data.map(item => ({
            studentId: item.studentId,
            studentName: item.name,
            birthDate: item.birthDate,
            gender: item.gender,
            password: item.password,
            majorId: item.majorId,
            enrollmentYear: item.enrollmentYear.split('-')[0],
            avatarPath: item.avatarPath,
            contact: item.contact,
            majorName: item.majorName
          }));
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取学生列表失败: ' + error.message
        });
      });
    },

    /* 创建考试 */
    createNewExam() {
      this.isEditing = true;
      this.showDialog = true;
      this.getAllNeed();
    },

    /* 将日期和时间组合转换为时间戳 */
    timeStamp(date, time) {
      return new Date(`${date}T${time}:00`).toISOString();
    },

    validateExamTime(rule, value, callback) {
      // 获取当前时间，并设置为分钟精度
      const now = new Date();
      now.setSeconds(0, 0);
      // const nowTimeStamp = now.getTime();

      // 获取开始时间和结束时间的时间戳，并设置为分钟精度
      const startTimeStamp = this.timeStamp(this.currentExam.startDate, this.currentExam.startTime);
      const endTimeStamp = this.timeStamp(this.currentExam.endDate, this.currentExam.endTime);

      // 将开始时间和结束时间的时间戳设置为分钟精度
      const startDateTime = new Date(startTimeStamp);
      startDateTime.setSeconds(0, 0);
      const endDateTime = new Date(endTimeStamp);
      endDateTime.setSeconds(0, 0);

      if (!this.currentExam.startDate || !this.currentExam.startTime || !this.currentExam.endDate || !this.currentExam.endTime) {
        callback();
      } else if (startDateTime.getTime() < now.getTime()) {
        callback(new Error('开始时间需晚于当前时间'));
      } else if (endDateTime.getTime() <= startDateTime.getTime()) {
        callback(new Error('结束时间需晚于开始时间'));
      } else {
        callback();
      }
    },


    /* 发布考试 */
    async confirmPublish() {
      this.$refs['examForm'].validate(valid => {
        this.disableButtons = true;
        console.log('valid: ', valid);
        if (valid) {
          if (this.currentExam.selectedClasses.length === 0 && this.currentExam.selectedStudents.length === 0) {
            this.$message({
              type: 'warning',
              message: '请选择班级或学生'
            });
            this.disableButtons = false;
            return;
          }

          const classList = [];
          this.currentExam.selectedClasses.forEach(item => {
            const classObject = { classId: item };
            classList.push(classObject);
          });

          const studentList = [];
          this.currentExam.selectedStudents.forEach(item => {
            const studentObject = { studentId: item };
            studentList.push(studentObject);
          });

          const requestExam = {
            examId: this.currentExam.examId,
            examName: this.currentExam.examName,
            startTime: this.timeStamp(this.currentExam.startDate, this.currentExam.startTime),
            endTime: this.timeStamp(this.currentExam.endDate, this.currentExam.endTime),
            paperId: this.currentExam.paperId,
            classes: classList,
            students: studentList,
            status: 1,
            creatorStaffId: this.userId
          };
          console.log('requestExam', requestExam);
          // console.log('selectedClasses', requestExam.classes);
          // console.log('selectedStudents', requestExam.students);

          createNewExam(requestExam).then(res => {
            console.log('res:', res);
            if (res.data.code === 1) {
              this.$message({
                type: 'success',
                message: '考试创建成功'
              });
              this.getAllExams();
              this.showDialog = false;
              this.currentExam = {
                examId: this.exams.length + 1,
                paperId: null,
                examName: '',
                creatorTeacherId: this.userId,
                examDate: '',
                startTime: '',
                endTime: '',
                status: null,
                selectedClasses: [],
                selectedStudents: []
              }
            }
          }).catch((error) => {
            console.log(error);
            this.$message({
              type: 'error',
              message: '出错了，请检查网络或联系管理员'
            });
          });
          this.disableButtons = false;
        } else {
          this.$message({
            type: 'error',
            message: '输入不合法，请检查'
          });
          this.disableButtons = false;
        }
      })
    },

    /* 存入草稿 */
    async saveDraft() {
      this.$refs['examForm'].validate(valid => {
        this.disableButtons = true;
        if (valid) {

          const classList = [];
          this.currentExam.selectedClasses.forEach(item => {
            const classObject = {classId: item};
            classList.push(classObject);
          });

          const studentList = [];
          this.currentExam.selectedStudents.forEach(item => {
            const studentObject = {studentId: item};
            studentList.push(studentObject);
          });

          const requestExam = {
            examId: this.currentExam.examId,
            examName: this.currentExam.examName,
            startTime: this.timeStamp(this.currentExam.startDate, this.currentExam.startTime),
            endTime: this.timeStamp(this.currentExam.startDate, this.currentExam.endTime),
            paperId: this.currentExam.paperId,
            classes: classList,
            students: studentList,
            status: 0,
            creatorStaffId: this.userId
          };
          console.log('requestExam', requestExam);

          createNewExam(requestExam).then(res => {
            console.log('res:', res);
            if (res.data.code === 1) {
              this.$message({
                type: 'success',
                message: '已存入草稿箱'
              });
              this.getAllExams();
              this.showDialog = false;
              const draft = {
                examName: requestExam.examName,
                selectedClasses: requestExam.classes,
                selectedStudents: requestExam.students,
              };
              this.draftList.push(draft);
            }
            this.currentExam = {
              examId: this.exams.length + 1,
              paperId: null,
              examName: '',
              creatorTeacherId: this.userId,
              examDate: '',
              startTime: '',
              endTime: '',
              status: null,
              selectedClasses: [],
              selectedStudents: []
            }
          }).catch((error) => {
            console.log(error);
            this.$message({
              type: 'error',
              message: '出错了: ' + error.message
            });
          });
          this.showDialog = false;
          this.disableButtons = false;
        } else {
          this.$message({
            type: 'error',
            message: '输入不合法，请检查'
          });
          this.disableButtons = false;
        }
      })
    },

    /* 前往草稿箱 */
    toDraftBox() {
      const url = this.$router.resolve({
        name: 'draft_box',
        query: { draftList: this.draftList }
      }).href;
      window.open(url, '_self');
    },

    /* 查看考试 */
    viewTask(event, exam) {
      if (event.target.closest(".analysisLink")) return;

      const url = this.$router.resolve({
        name: 'check_exam',
        query: {
          examId: exam.examId,
          paperId: exam.paperId,
          finished: exam.finished
        }
      }).href;
      window.open(url, '_self'); // 在新标签页打开
    },

    changeStatus(value) {
      this.filter = value;
      this.currentPage = 1; // 重置分页到第一页
    },

    /* 处理分页 */
    handlePageChange(page) {
      this.currentPage = page;
    }
  },

  created() {
    this.getAllExams(); // 初次加载时获取任务数据
  }
};
</script>



<style scoped>
.mainContent {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  width: 100%;
}

.footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  width: 100%;
}

.filter {
  display: flex;
  align-items: center;
}

h2 {
  font-size: 15px;
  color: darkgrey;
}

.dialogFooter {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}

.taskList {
  display: flex;
  flex-direction: column;
  width: 100%;
}

.taskCard {
  margin-bottom: 10px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.taskCard:hover {
  background-color: rgba(230, 247, 255, 0.32);
}

.pagination {
  align-self: center;
  margin-top: 20px;
}

.radioGroup {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-left: 20px;
}

.radioOption {
  display: inline-flex;
  align-items: center;
  position: relative;
}

/* 隐藏原生单选按钮 */
.radioOption input[type="radio"] {
  display: none;
}

/* 自定义的单选按钮外观 */
.customRadio {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  margin-right: 10px;
  position: relative;
  padding-left: 24px; /* 给文本添加一定的间距 */
}

/* 圆圈边框 */
.customRadio::before {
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
.radioOption input[type="radio"]:checked + .customRadio::after {
  content: "";
  position: absolute;
  top: 6px; /* 相对于外圈垂直居中 */
  left: 4px; /* 相对于外圈水平居中 */
  width: 6px;
  height: 6px;
  background-color: #E99D42;
  border-radius: 50%;
}

.labelText {
  font-size: 14px;
  color: #333;
}

.icon {
  margin-right: 10px; /* 控制图标与内容的间距 */
}

.taskIconComplete {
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

.taskIconDoing {
  width: 45px; /* 图标的宽度，可以根据需要调整 */
  height: 45px; /* 图标的高度，可以根据需要调整 */
  border-radius: 5px;
  background-color: #E99D42; /* 图标背景色，可以根据需要调整 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
}

.taskIconIncomplete {
  width: 45px; /* 图标的宽度，可以根据需要调整 */
  height: 45px; /* 图标的高度，可以根据需要调整 */
  border-radius: 5px;
  background-color: rgba(233, 157, 66, 0.5); /* 图标背景色，可以根据需要调整 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
}

.taskContent {
  display: flex;
  align-items: center;
}

.taskInfo {
  margin-left: 5px;
  display: flex;
  flex-direction: column;
}

.analysisLink {
  font-size: 14px;
  color: rgba(233, 157, 66, 0.75);
}

.taskStatus {
  display: inline-flex;
  align-items: center;
  gap: 5px; /* 控制“已完成/未完成”与“智能分析”的间距 */
}

::v-deep .el-dialog__header {
  padding-bottom: 0;
}

::v-deep .el-dialog__body {
  padding-bottom: 0;
}

::v-deep .el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: #E99D42;
  color: #fff;
}

::v-deep .el-pagination .el-pager li:not(.active):not(.disabled):hover {
  color: #E99D42;
}
</style>
