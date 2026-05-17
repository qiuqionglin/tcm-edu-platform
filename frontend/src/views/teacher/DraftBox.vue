<template>
  <el-main>
    <div class="examList">
      <!-- 筛选和新增按钮 -->
      <div class="header">
        <h3>草稿箱</h3>
      </div>

      <!-- 试题列表 -->
      <el-table :data="filteredExams" style="width: 100%">
        <el-table-column prop="index" label="序号" width="100"></el-table-column>
        <el-table-column prop="examName" label="考试名称" width="250"></el-table-column>
        <el-table-column prop="modifyTime" label="修改时间" width="200"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="200"></el-table-column>
        <el-table-column prop="lastingTime" label="考试时长" width="150"></el-table-column>
        <el-table-column label="操作" width="210">
          <template slot-scope="scope">
<!--            <el-button size="small" @click="editExam(scope.$index, scope.row)">编辑</el-button>-->
            <el-button size="small" type="danger" @click="deleteExam(scope.$index, scope.row)">删除</el-button>
            <el-button size="small" type="success" @click="editExam(scope.$index, scope.row)">发布</el-button>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 编辑考试弹窗 -->
    <el-dialog title="编辑考试" :visible.sync="showDialog" width="30%" style="font-weight: 700">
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
        <el-button type="primary" @click="publishExam" style="width: 100%">发布考试</el-button>
        <el-button @click="saveDraft" style="width: 100%">存入草稿</el-button>
      </div>
    </el-dialog>
  </el-main>
</template>

<script>
import { deleteDraft } from "@/api/teacherUser";
import { getClasses } from "@/api/teacherUser";
import { getDraftExams } from "@/api/teacherUser";
import { getPapers } from "@/api/teacherUser";
import { getStudents } from "@/api/teacherUser";
// import { publishDraft } from "@/api/teacherUser";
import { updateExam } from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      exams: [],
      papers: [],
      classes: [],
      students: [],
      currentExam: {
        index: null,
        examId: null,
        paperId: null,
        examName: '',
        creatorTeacherId: '',
        creationDate: '',
        modifyTime: '',
        startDate: '',
        startTime: '',
        endDate: '',
        endTime: '',
        lastingTime: null,
        status: null,
        selectedClasses: [{
          classId: ''
        }],
        selectedStudents: [{
          studentId: ''
        }],
      },
      latestModifyId: null,
      currentPage: 1,
      pageSize: 5,
      totalTasks: 0,  // 从后端获取的任务总数
      showDialog: false,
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
    /* 按页大小分割数据 */
    filteredExams() {
      let filtered = this.exams;
      return filtered.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize);
    },

    /* 计算数据条数 */
    total() {
      return this.exams.length;
    }
  },

  methods: {
    /* 获取库内考试列表 */
    async getDraftExams() {
      console.log("userId:", this.userId);
      getDraftExams(this.userId).then(res => {
        console.log('res: ', res);
        let index = 1;
        if (res.data.code === 1) {
          this.exams = res.data.data.map((item) => ({
            index: index++,
            examId: item.examId,
            paperId: item.paperId,
            examName: item.examName,
            creatorTeacherId: item.creatorTeacherId,
            creationDate: this.formatDateTime(item.creationDate),
            modifyTime: item.examId === this.latestModifyId ? this.formatDateTime(new Date()) : this.formatDateTime(item.creationDate),
            startTime: this.formatDateTime(item.startTime),
            endTime: this.formatDateTime(item.endTime),
            lastingTime: this.calculateDuration(item.startTime, item.endTime),
            status: item.status,
          }));
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取考试列表失败，请检查网络或联系管理员'
        });
      });
    },

    /* 获取修改考试所需信息 */
    async getAllNeed() {
      console.log('userId:', this.userId)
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
          message: '获取试卷列表失败，请检查网络或联系管理员'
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
          }));
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取班级列表失败，请检查网络或联系管理员'
        });
      });

      // 获取学生列表
      getStudents(this.userId).then(res => {
        if (res.data.code === 1) {
          console.log('students:', res);
          this.students = res.data.data.map(item => ({
            studentId: item.studentId,
            studentName: item.name,
          }));
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '获取学生列表失败，请检查网络或联系管理员'
        });
      });
    },

    /* 根据时间戳计算考试时间 */
    calculateDuration(startTime, endTime) {
      const start = new Date(startTime);
      const end = new Date(endTime);
      // 转换为分钟
      return (end.getTime() - start.getTime()) / 1000 / 60 + "分钟";
    },

    /* 格式化时间戳为可读格式 */
    formatDateTime(timeStamp) {
      const dateTime = new Date(timeStamp);
      return `${dateTime.getFullYear()}-${String(dateTime.getMonth() + 1).padStart(2, '0')}-${String(dateTime.getDate()).padStart(2, '0')} ${String(dateTime.getHours()).padStart(2, '0')}:${String(dateTime.getMinutes()).padStart(2, '0')}:${String(dateTime.getSeconds()).padStart(2, '0')}`;
    },

    /* 将日期和时间组合转换为时间戳 */
    timeStamp(date, time) {
      return new Date(`${date}T${time}`).toISOString();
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

    /* 编辑考试 */
    editExam(index, row) {
      this.editIndex = index;
      this.currentExam = {
        examId: row.examId,
        paperId: row.paperId,
        examName: row.examName,
        creatorTeacherId: this.userId,
        startDate: row.startTime.split(' ')[0],
        startTime: row.startTime.split(' ')[1],
        endDate: row.endTime.split(' ')[0],
        endTime: row.endTime.split(' ')[1],
        status: 0,
        selectedClasses: [],
        selectedStudents: []
      }
      console.log('currentExam: ', this.currentExam);
      this.showDialog = true;
      this.getAllNeed();
    },

    /* 发布考试 */
    async publishExam() {
      this.$refs['examForm'].validate(valid => {
        if (valid) {
          if (this.currentExam.selectedClasses.length === 0 && this.currentExam.selectedStudents.length === 0) {
            this.$message({
              type: 'warning',
              message: '请选择班级或学生'
            });
            return;
          }

          this.$confirm('是否确认发布该考试?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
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
              endTime: this.timeStamp(this.currentExam.startDate, this.currentExam.endTime),
              paperId: this.currentExam.paperId,
              classes: classList,
              students: studentList,
              status: 1,
              creatorStaffId: this.userId
            };
            console.log('requestExam', requestExam);

            updateExam(requestExam).then(res => {
              console.log('res:', res);
              if (res.data.code === 1) {
                this.$message({
                  type: 'success',
                  message: '考试发布成功'
                });
                this.getDraftExams();
                this.showDialog = false;
              } else {
                this.$message({
                  type: 'error',
                  message: '考试发布失败: ' + res.data.msg
                });
              }
            }).catch((error) => {
              console.log(error);
              this.$message({
                type: 'error',
                message: '出错了: ' + error.message
              });
            });
            //
            // publishDraft(this.currentExam.examId).then(res => {
            //   if (res.data.code === 1) {
            //     this.$message({
            //       type: 'success',
            //       message: '考试发布成功'
            //     });
            //     this.getDraftExams();
            //     this.showDialog = false;
            //   } else {
            //     this.$message({
            //       type: 'error',
            //       message: '考试发布失败，请联系管理员'
            //     });
            //   }
            // }).catch((error) => {
            //   console.log(error);
            //   this.$message({
            //     type: 'error',
            //     message: '出错了: ' + error.message
            //   });
            // });
          }).catch(() => {
            this.$message({
              type: 'info',
              message: '已取消发布'
            });
          });
        } else {
          this.$message({
            type: 'error',
            message: '输入不合法，请检查'
          });
        }
      });

    },

    /* 弹窗确认事件 */
    async saveDraft() {
      this.$refs['examForm'].validate(valid => {
        if (valid) {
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
            endTime: this.timeStamp(this.currentExam.startDate, this.currentExam.endTime),
            paperId: this.currentExam.paperId,
            classes: classList,
            students: studentList,
            status: 0,
            creatorStaffId: this.userId
          };
          console.log('requestExam', requestExam);

          updateExam(requestExam).then(res => {
            console.log('res:', res);
            if (res.data.code === 1) {
              this.$message({
                type: 'success',
                message: '考试编辑成功'
              });
              this.getDraftExams();
              this.showDialog = false;
              this.latestModifyId = this.currentExam.examId;
            } else {
              this.$message({
                type: 'error',
                message: '考试编辑失败: ' + res.data.msg
              });
            }
          }).catch((error) => {
            console.log(error);
            this.$message({
              type: 'error',
              message: '出错了: ' + error.message
            });
          });
        } else {
          this.$message({
            type: 'error',
            message: '输入不合法，请检查'
          });
        }
      })

    },

    /* 删除考试 */
    async deleteExam(index, row) {
      this.$confirm('此操作将永久删除该试题, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 删除试题
        deleteDraft(row.examId).then(response => {
          if (response.data.code === 1) {
            this.$message({
              type: 'success',
              message: '考试删除成功!'
            });
            this.$router.go(0);
          } else {
            this.$message({
              type: 'error',
              message: '考试删除失败: ' + response.data.message
            });
          }
        }).catch(() => {
         this.$message({
           type: 'error',
           message: '响应延迟，请等待刷新后重试......'
         })
          this.$router.go(0);
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    },

    /* 处理翻页 */
    handlePageChange(page) {
      this.currentPage = page;
    }
  },

  created() {
    this.getDraftExams();
    this.getAllNeed();
  }
};
</script>

<style scoped>
.examList {
  padding: 0 20px 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.dialogFooter {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}

::v-deep .el-dialog__body {
  padding-bottom: 10px;
}
</style>
