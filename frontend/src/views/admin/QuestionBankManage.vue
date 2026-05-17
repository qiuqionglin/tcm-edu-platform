<template>
  <el-container>
    <el-main style="overflow: hidden">
      <div class="search-and-add">
        <el-input 
          v-model="inputSearch" 
          clearable 
          placeholder="输入试题库名称搜索" 
          style="width: 300px; margin-right: 20px;">
        </el-input>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button type="primary" @click="addNewQuestionBank">新增题库</el-button>
      </div>
      <!-- 表格 -->
      <el-table :data="filteredTableData" stripe style="width: 100%;">
        <el-table-column label="编号" prop="questionTypeId" align="center"></el-table-column>
        <el-table-column label="试题库名称" prop="questionTypeName" align="center"></el-table-column>
        <el-table-column align="center">
          <template slot-scope="scope">
            <el-button size="mini" type="text"
                       :style="{color: scope.row.isEnabled === 1? 'rgba(187,187,187,0.73)' : '#8b0000'}"
                       @click="toggleState(scope.row)">
              {{ scope.row.isEnabled === 1? '停用' : '启用' }}
            </el-button>
            <el-button size="mini" type="danger"
                       @click="handleDelete(scope.row.questionTypeId, scope.row.questionTypeName)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页，居中显示 -->
      <el-pagination
          style="display: flex; justify-content: center; margin-bottom: 20px; width: 100%;"
          layout="prev, pager, next"
          :total="filteredTotal"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"/>
    </el-main>
  </el-container>
</template>

<script>
import { getQuestionBankTypeList, deleteQuestionBankType, addQuestionBankType, disableOrAbleQuestionBankType } from "@/api/manageUser";

export default {
  data() {
    return {
      allTableData: [], // 原始表格数据，连接后端清空
      tableData: [], // 当前显示的表格数据
      search: '', // 搜索框内容
      inputSearch: '',
      pageSize: 9, // 每页显示条数
      currentPage: 1, // 当前页
    };
  },
  computed: {
    filteredTableData() {
      let filteredData;
      let templateSearch = "";
      if (this.inputSearch === '') {
        templateSearch = '';
      } else if(this.search === this.inputSearch){
        templateSearch = this.search;
      }
      filteredData = this.search
        ? this.allTableData.filter((data) =>
            data.questionTypeName.toLowerCase().includes(templateSearch.toLowerCase())
          )
        : this.allTableData;
      // 处理分页
      const start = (this.currentPage - 1) * this.pageSize;
      const end = this.currentPage * this.pageSize;
      return filteredData.slice(start, end);
    },
    filteredTotal() {
      let templateSearch = "";
      if (this.inputSearch === '') {
        templateSearch = '';
      } else if(this.search === this.inputSearch){
        templateSearch = this.search;
      }
      return this.search
        ? this.allTableData.filter((data) =>
            data.questionTypeName.toLowerCase().includes(templateSearch.toLowerCase())
          ).length
        : this.allTableData.length;
    }
  },
  methods: {
    async fetchDataForCurrentPage() {
      try {
        const response = await getQuestionBankTypeList();
        if (response.status === 200) {
          this.allTableData = response.data.data;
          this.tableData = this.allTableData;
        } else {
          console.error('获取数据失败:', response);
          this.$message({
            type: 'error',
            message: '从后端获取试题信息失败，请检查网络或联系管理员',
          });
        }
      } catch (error) {
        console.error('请求出错:', error);
        this.$message({
          type: 'error',
          message: error.message,
        });
      }
    },
    handleSearch() {
      this.search = this.inputSearch.trim();
    },
    handlePageChange(page) {
      this.currentPage = page;
      this.fetchDataForCurrentPage();
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.fetchDataForCurrentPage();
    },
    async handleDelete(questionTypeId, questionTypeName) {
      // 删除逻辑
      this.$confirm(`此操作将永久删除试题库 "${questionTypeName}"（编号：${questionTypeId}），是否继续?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(async () => {
        try {
          const formData = new FormData();
          formData.append('question_bank_name', questionTypeName);
          formData.append('questionBankTypeId', questionTypeId);
          const response = await deleteQuestionBankType('/delete-question-bank-type', formData);
          if (response.status === 200 && response.data.code === 1) {
            this.allTableData = this.allTableData.filter(item => item.questionTypeId !== questionTypeId);
            this.currentPage = 1;
            this.$message({
              type: 'success',
              message: '删除成功!',
            });
          } else {
            console.error('删除操作后端返回失败:', response);
            this.$message({
              type: 'error',
              message: '删除试题库失败，请联系管理员',
            });
          }
        } catch (error) {
          console.error('删除请求出错:', error);
          this.$message({
            type: 'error',
            message: '删除试题库出现网络问题，请检查网络或联系管理员',
          });
        }
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除',
        });
      });
    },
    async toggleState(row) {
      try {
        const formData = new FormData();
        formData.append('question_bank_id', row.questionTypeId);
        const response = await disableOrAbleQuestionBankType(formData);
        if (response.status === 200 && response.data.code === 1) {
          row.isEnabled = row.isEnabled === 1 ? 0 : 1;
          this.$message({
            type: 'success',
            message: `成功${row.isEnabled === 1 ? '启用' : '停用'}试题库 "${row.questionTypeName}"!`,
          });
        } else {
          console.error('更改状态操作后端返回失败:', response);
          this.$message({
            type: 'error',
            message: '启用/停用试题库失败，请联系管理员',
          });
        }
      } catch (error) {
        console.error('更改请求出错:', error);
        this.$message({
          type: 'error',
          message: '启用/停用试题库出现网络问题，请检查网络或联系管理员',
        });
      }
    },
    addNewQuestionBank() {
      // 新增题库逻辑
      this.$prompt('', '新增试题库分类', {
        center: true,
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValidator: (value) => {
          if (!value) {
            return '试题库名称不能为空'; // 输入不能为空
          }
          return true;
        },
      }).then(async ({ value }) => {
        try {
          const url = `/add-question-bank-type?new_question_bank_name=${encodeURIComponent(value)}`;
          const response = await addQuestionBankType(url);
          if (response.status === 200 && response.data.code === 1) {
            console.log('添加操作后端返回成功:', response);
            this.fetchDataForCurrentPage();
            this.currentPage = 1; // 重置到第一页
            this.$message({
              type: 'success',
              message: `试题库 "${value}" 成功添加!`,
            });
          } else {
            console.error('添加操作后端返回失败:', response);
            this.$message({
              type: 'error',
              message: response.data.msg,
            });
          }
        } catch (error) {
          console.error('添加请求出错:', error);
          this.$message({
            type: 'error',
            message: '添加试题库出现网络问题，请检查网络或联系管理员',
          });
        }
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '取消输入',
        });
      });
    },
  },
  mounted() {
    this.fetchDataForCurrentPage();
  },
};
</script>

<style scoped>
.search-and-add {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
.el-pagination {
  position: fixed;
  top: 90%;
  left: 60%;
  transform: translateX(-50%);
}
</style>
