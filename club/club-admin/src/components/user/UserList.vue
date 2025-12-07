<template>
  <div v-if="userPage != null">
    <el-form :inline="true" size="small">
      <el-form-item label="用户名称">
        <el-input placeholder="请输入用户名称" prefix-icon="el-icon-search" v-model="userName" class="input-with-select"
                  width="120px"></el-input>
      </el-form-item>
      <el-form-item label="用户类型">
        <el-select v-model="userTypeId" placeholder="请选择用户类型">
          <el-option label="所有" value=""></el-option>
          <el-option v-for="userType in 4" :key="userType.id" :label="userType.type" :value="userType.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="find" icon="el-icon-search">查询</el-button>
        <el-button type="success" icon="el-icon-plus" @click="addPage">添加</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="userData" stripe style="width:100%" size="mini" border>
      <el-table-column prop="id" label="id" width="90"></el-table-column>
      <el-table-column prop="name" label="用户姓名" width="90" :sortable="true"></el-table-column>
      <!-- 性别列修改：根据0/1显示对应文字 -->
      <el-table-column label="性别" width="90" :sortable="true">
        <template slot-scope="scope">
          {{ getSexText(scope.row.sex) }}
        </template>
      </el-table-column>
      <el-table-column prop="account" label="用户账号" width="190" :sortable="true"></el-table-column>
      <el-table-column prop="institute" label="学院" width="100" :sortable="true"></el-table-column>
      <!-- 创建时间格式化 -->
      <el-table-column label="用户创建时间" width="180" :sortable="true">
        <template slot-scope="scope">
          {{ scope.row.createTime }}
        </template>
      </el-table-column>
      <!-- 最后登录时间格式化 -->
      <el-table-column label="最后次登录时间" width="180" :sortable="true">
        <template slot-scope="scope">
          {{ formatDate(scope.row.lastLoginTime) }}
        </template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="270">
        <template slot-scope="scope">
          <el-button type="primary" icon="el-icon-edit" @click="editPage(scope.row)" size="mini">编辑</el-button>
          <el-button type="danger" icon="el-icon-delete" @click="deleteUser(scope.row)" size="mini">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="page" background layout="total, sizes, prev, pager, next" :current-page.sync="currentPage"
                   :total="userPage.total" @current-change="refreshuserPage"
                   :page-size="userPage.pageSize"></el-pagination>
  </div>
</template>

<script>
const OK = 200;
export default {
  data() {
    return {
      userPage: {},
      userData: [],
      currentPage: 1,
      userSearch: {},
      userName: '', // 补充v-model绑定的变量
      userTypeId: '' // 补充v-model绑定的变量
    };
  },
  components: {},
  methods: {
    getUserPage: function (pageNum, pageSize) {
      var typeId = this.$route.query.userTypeId;
      this.typeId = typeId;
      console.log(typeId);
      this.$axios
        .get('/api/users', {
          params: {
            pageNum: pageNum,
            pageSize: pageSize,
            userName: this.userName, // 补充查询参数
            userTypeId: this.userTypeId, // 补充查询参数
            ...this.userSearch
          }
        })
        .then(res => {
          if (res.data.code == OK) {
            this.userPage = res.data.data;
            this.userData = this.userPage.list;
            console.log(this.userData);
          } else {
            this.$message.error(res.data.data);
          }
        });
    },
    editPage: function (row) {
      var id = row.id;
      console.log(row.id);
      this.$router.push({ name: 'EditUser', query: { id: id } });
    },
    addPage: function () {
      this.$router.push({ name: 'AddUser' });
    },
    deleteDao: function (id) {
      this.$axios.delete('/api/users/' + id).then(res => {
        if (res.data.code == OK) {
          this.$message.success('删除成功');
          this.getUserPage(this.currentPage, this.userPage.pageSize || 8); // 用当前页大小刷新
        } else {
          this.$message.error(res.data.data);
        }
      });
    },
    deleteUser: function (row) {
      this.$confirm('此操作将永久删除该用户, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          this.deleteDao(row.id);
        })
        .catch(() => {
          this.$message({
            type: 'info',
            message: '已取消删除'
          });
        });
    },
    refreshuserPage: function () {
      this.getUserPage(this.currentPage, this.userPage.pageSize || 8);
    },
    find: function () {
      this.currentPage = 1; // 查询时重置到第一页
      this.getUserPage(this.currentPage, this.userPage.pageSize || 8);
    },
    // 性别转换：0->男，1->女，其他显示未知
    getSexText(sex) {
      if (sex === 0 || sex === '0') return '男';
      if (sex === 1 || sex === '1') return '女';
      return '未知';
    },
    // 日期格式化：处理时间戳（秒/毫秒）转正常日期
    formatDate(time) {
      if (!time) return '无';
      // 处理时间戳：如果是10位则转为13位（秒转毫秒）
      const timestamp = typeof time === 'number' ? time : Number(time);
      const date = new Date(timestamp.toString().length === 10 ? timestamp * 1000 : timestamp);
      
      // 转为东八区时间
      const offset = 8 * 60 * 60 * 1000;
      const localDate = new Date(date.getTime() + offset);
      
      // 格式化：年-月-日 时:分:秒
      return localDate.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      });
    }
  },
  created() {
    this.getUserPage(1, 8);
  },
  watch: {
    $route(to, from) {
      this.getUserPage(this.currentPage, this.userPage.pageSize || 8);
    }
  }
};
</script>
<style scoped>
@import "../../css/common.css";

/* 可选：优化表格样式，保持与之前页面风格统一 */
::v-deep .el-table td,
::v-deep .el-table th {
  padding: 10px 8px !important;
}

::v-deep .el-table--mini td,
::v-deep .el-table--mini th {
  font-size: 13px !important;
}

.page {
  margin-top: 15px;
  text-align: right;
}
</style>