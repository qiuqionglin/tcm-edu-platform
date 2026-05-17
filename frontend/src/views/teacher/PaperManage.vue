<template>
  <el-main>
    <div class="paperList">
      <!-- 筛选和新增按钮 -->
      <div class="header">
        <el-button type="warning" icon="el-icon-plus" @click="addNewPaper">创建试卷</el-button>
      </div>

      <!-- 试卷列表 -->
      <el-table :data="filteredPapers" style="width: 100%">
        <el-table-column prop="index" label="试卷编号" width="150"></el-table-column>
        <el-table-column prop="paperName" label="试卷名称" width="280"></el-table-column>
        <el-table-column prop="creationTime" label="创建时间" width="280"></el-table-column>
        <el-table-column prop="totalScore" label="总分" width="150"></el-table-column>
        <el-table-column label="操作" width="240">
          <template slot-scope="scope">
            <el-button size="mini" @click="editPaper(scope.$index, scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="deletePaper(scope.$index, scope.row)">删除</el-button>
            <el-button size="mini" type="success" @click="previewPaper(scope.$index, scope.row)">预览</el-button>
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

    <!-- 试卷预览弹窗 -->
    <el-dialog :title="currentPaper.paperName" :visible.sync="previewVisible" width="80%"
               style="font-weight: 700; max-height: 80vh; overflow-y: auto; text-align: center;">
      <div v-for="(question, index) in previewQuestions" :key="index" class="questionItem">
        <div class="stem">{{ index + 1 }}. {{ question.stem }}</div>
        <el-input class="diagnosisAnswer" :placeholder="`诊断分数: ${question.diagnosisScore}`"></el-input>
        <el-input class="prescriptionAnswer" :placeholder="`处方分数: ${question.prescriptionScore}`"></el-input>
      </div>
      <span slot="footer" class="dialogFooter">
        <el-button @click="previewVisible = false">关 闭</el-button>
      </span>
    </el-dialog>
  </el-main>
</template>

<script>
import { getPapers } from "@/api/teacherUser";
import { deletePaper } from "@/api/teacherUser";
import { getSpecificPaper } from "@/api/teacherUser";

export default {
  data() {
    return {
      userId: this.$store.getters.getUserId,
      papers: [],  // 试题列表
      questions: [],  // 题目列表
      currentPaper: {
        index: null,
        paperId: null,
        paperName: '',
        creationTime: '',
        creatorId: '',
        modifyTime: '',
        totalScore: null,
        selectedQuestions: [],
      },
      currentPage: 1,
      pageSize: 5,
      isEditing: false,
      editIndex: null,
      previewVisible: false,
      previewQuestions: []
    };
  },

  computed: {
    /* 按页大小分割数据 */
    filteredPapers() {
      let filtered = this.papers;
      return filtered.slice((this.currentPage - 1) * this.pageSize, this.currentPage * this.pageSize);
    },

    /* 计算数据条数 */
    total() {
      return this.papers.length;
    }
  },

  methods: {
    /* 获取库内试卷列表 */
    async getAllPapers() {
      console.log(this.userId);
      getPapers(this.userId).then(res => {
        let index = 1;
        if (res.data.code === 1) {
          console.log('res:', res);
          this.papers = res.data.data.map(item => ({
            index: index++,
            creationTime: this.formatDateTime(item.creationTime),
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
    },

    /* 格式化时间戳为可读格式 */
    formatDateTime(timeStamp) {
      const dateTime = new Date(timeStamp);
      return `${dateTime.getFullYear()}-${String(dateTime.getMonth() + 1).padStart(2, '0')}-${String(dateTime.getDate()).padStart(2, '0')} ${String(dateTime.getHours()).padStart(2, '0')}:${String(dateTime.getMinutes()).padStart(2, '0')}:${String(dateTime.getSeconds()).padStart(2, '0')}`;
    },

    /* 新增试卷 */
    addNewPaper() {
      const url = this.$router.resolve({
        name: 'edit_paper',
        query: {
          isEditing: false
        }
      }).href;
      window.open(url, '_self');
    },

    /* 编辑试卷 */
    editPaper(index, row) {
      const url = this.$router.resolve({
        name: 'edit_paper',
        query: {
          paperId: row.paperId,
          isEditing: true
        }
      }).href;
      window.open(url, '_self');
    },

    /* 预览试卷 */
    previewPaper(index, row) {
      this.currentPaper.paperName = row.paperName ;
      const paperId = row.paperId;
      getSpecificPaper(paperId).then(res => {
        if (res.data.code === 1) {
          this.$message({
            type: 'success',
            message: '试卷获取成功'
          });
          this.previewVisible = true;
          this.previewQuestions = res.data.data[0].questionBanks;
        }
      }).catch((error) => {
        console.log(error);
        this.$message({
          type: 'error',
          message: '试卷获取失败: ' + error.message
        });
      });
    },

    /* 删除试卷 */
    async deletePaper(index, row) {
      this.$confirm('此操作将永久删除该试题, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const paperId = row.paperId;
        deletePaper(paperId).then(res => {
          console.log(paperId);
          if (res.data.code === 1) {
            this.$message({
              type: 'success',
              message: '试卷删除成功'
            });
            this.getAllPapers();
          } else {
            this.$message({
              type: 'error',
              message: '试卷删除失败'
            });
          }
        }).catch((error) => {
          console.log(error);
          this.$message({
            type: 'error',
            message: '试卷删除失败: ' + error.message
          });
        });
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
    this.getAllPapers();
  }
};
</script>


<style scoped>
.paperList {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
}

.footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
}

.questionItem {
  margin-bottom: 20px;
}

.stem {
  margin-bottom: 10px;
  min-height: 48px;
  border-radius: 8px;
  background-color: rgba(244, 206, 152, 0.6);
  border: 1px solid #A16222;
  text-align: left;
  display: flex;
  align-items: center;
  padding: 0 16px;
  color: #744E20;
  font-weight: 400;
}

.diagnosisAnswer,
.prescriptionAnswer {
  margin-bottom: 10px;
  width: 100%;
}

.dialogFooter {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

::v-deep .el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: #E99D42;
  color: #fff;
}

::v-deep .el-pagination .el-pager li:not(.active):not(.disabled):hover {
  color: #E99D42;
}
</style>
