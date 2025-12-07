<template>    
  <div class="my-applications container">    
    <div class="header">    
      <h2>我的社团申请</h2>    
    </div>    
        
    <!-- 表格添加width="100%"，移除固定宽度，使用min-width保证最小显示空间 -->
    <el-table 
      :data="applicationData" 
      stripe 
      border 
      v-loading="loading"
      width="100%"
      :header-cell-style="{ 'text-align': 'center' }"
      :cell-style="{ 'text-align': 'center' }"
    >    
      <el-table-column 
        prop="clubName" 
        label="社团名称" 
        min-width="180"  
      >    
        <template slot-scope="scope">    
          <router-link 
            :to="`/clubs/${scope.row.clubId}`"
            class="club-link"
          >    
            {{ scope.row.clubName || '社团名称获取中...' }}    
          </router-link>    
        </template>    
      </el-table-column>    
          
      <el-table-column 
        prop="createTime" 
        label="申请时间" 
        min-width="160"  
      >    
        <template slot-scope="scope">    
          {{ formatDate(scope.row.createTime) }}    
        </template>    
      </el-table-column>    
          
      <el-table-column 
        prop="status" 
        label="审核状态" 
        min-width="120"  
      >    
        <template slot-scope="scope">    
          <el-tag :type="getStatusType(scope.row.status)" size="mini">    
            {{ getStatusText(scope.row.status) }}    
          </el-tag>    
        </template>    
      </el-table-column>    
          
      <el-table-column 
        label="操作" 
        width="120"  
        align="center"
      >    
        <template slot-scope="scope">    
          <el-button     
            v-if="scope.row.status === 0"     
            type="danger"     
            size="mini"     
            @click="cancelApplication(scope.row)"    
          >    
            取消申请    
          </el-button>    
          <span v-else-if="scope.row.status === 1" class="success-text">已通过</span>    
          <span v-else-if="scope.row.status === 2" class="danger-text">已拒绝</span>    
        </template>    
      </el-table-column>    
    </el-table>    
      
    <div class="empty-tip" v-if="!loading && applicationData.length === 0">  
      <p>暂无社团申请记录</p>  
      <router-link to="/clubs" class="link-btn">去社团列表看看</router-link>  
    </div>
  </div>    
</template>   
    
<script>    
const OK = 200;    
    
export default {    
  name: 'MyApplications',    
  data() {    
    return {    
      applicationData: [],    
      loading: false,    
      userId: null    
    };    
  },    
      
  methods: {    
    // 获取用户社团申请记录    
    getMyApplications() {    
      if (!this.userId) {    
        this.$message.warning('请先登录');    
        this.$router.push('/login');    
        return;    
      }    
          
      this.loading = true;    
      this.$axios.get(`/api/clubMembers/user/${this.userId}`)    
        .then(res => {    
          if (res.data.code === OK) {    
            this.applicationData = res.data.data || [];    
            // 获取社团详细信息    
            this.getClubDetails();    
          } else {    
            this.$message.error(res.data.msg || '获取申请记录失败');    
          }    
        })    
        .catch(error => {    
          console.error('获取申请记录失败:', error);    
          this.$message.error('网络错误，请稍后重试');    
        })    
        .finally(() => {    
          this.loading = false;    
        });    
    },    
        
    // 获取社团详细信息    
    getClubDetails() {    
      const promises = this.applicationData.map(application => {    
        return this.$axios.get(`/api/clubs/${application.clubId}`)    
          .then(res => {    
            if (res.data.code === OK) {    
              application.clubName = res.data.data.name;    
            }    
          })    
          .catch(() => {    
            application.clubName = '社团已删除';    
          });    
      });    
          
      Promise.all(promises).then(() => {    
        // 强制更新视图    
        this.$forceUpdate();    
      });    
    },    
        
    // 取消申请    
    cancelApplication(application) {    
      this.$confirm('确定要取消申请吗？', '提示', {    
        confirmButtonText: '确定',    
        cancelButtonText: '取消',    
        type: 'warning'    
      }).then(() => {    
        this.$axios.delete(`/api/clubMembers/${application.id}`)    
          .then(res => {    
            if (res.data.code === OK) {    
              this.$message.success('取消申请成功');    
              this.getMyApplications(); // 刷新列表    
            } else {    
              this.$message.error(res.data.msg || '取消失败');    
            }    
          })    
          .catch(error => {    
            console.error('取消申请失败:', error);    
            this.$message.error('网络错误，请稍后重试');    
          });    
      });    
    },    
        
    // 获取状态类型    
    getStatusType(status) {    
      const types = { 0: 'info', 1: 'success', 2: 'danger' };    
      return types[status] || 'info';    
    },    
        
    // 获取状态文本    
    getStatusText(status) {    
      const texts = { 0: '待审核', 1: '已通过', 2: '已拒绝' };    
      return texts[status] || '未知';    
    },    
        
    // 格式化日期    
    formatDate(dateStr) {    
      if (!dateStr) return '';    
      const date = new Date(dateStr - 8 * 60 * 60 * 1000); // 转为东八区时间  
      return date.toLocaleString('zh-CN');    
    },    
        
    // 获取当前用户ID    
    getUserId() {    
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');    
      this.userId = userInfo.id;    
      return this.userId;    
    }    
  },    
      
  created() {    
    this.getUserId();    
    this.getMyApplications();    
  }    
};    
</script>    
    
   
<style scoped>    
.my-applications {    
  padding: 20px;    
  min-height: calc(100vh - 200px);    
}    
    
.header {    
  margin-bottom: 20px;    
  padding-bottom: 10px;    
  border-bottom: 1px solid #eee;    
}    
    
.header h2 {    
  color: #333;    
  font-size: 24px;    
  margin: 0;    
}    
    
/* 空状态样式优化 */
.empty-tip {    
  text-align: center;    
  padding: 80px 0;    
  color: #999;    
  background-color: #fafafa;    
  border-radius: 8px;    
  margin-top: 20px;    
}    
    
.link-btn {    
  color: #409EFF;    
  text-decoration: none;    
  margin-top: 15px;    
  display: inline-block;    
  padding: 6px 16px;    
  border: 1px solid #409EFF;    
  border-radius: 4px;    
  transition: all 0.3s ease;    
}    
    
.link-btn:hover {    
  text-decoration: none;    
  background-color: #409EFF;    
  color: #fff;    
}    
    
/* 状态文本样式优化 */
.success-text {    
  color: #67C23A;    
  font-size: 14px;    
  display: inline-block;    
  padding: 2px 8px;    
  background-color: #f0f9eb;    
  border-radius: 4px;    
}    
    
.danger-text {    
  color: #F56C6C;    
  font-size: 14px;    
  display: inline-block;    
  padding: 2px 8px;    
  background-color: #fef0f0;    
  border-radius: 4px;    
}    
    
/* 链接样式优化 */
a {    
  color: #409EFF;    
  text-decoration: none;    
}    
    
a:hover {    
  text-decoration: underline;    
}    
    
/* 社团名称链接样式，防止文字溢出 */
.club-link {    
  display: inline-block;    
  max-width: 100%;    
  white-space: nowrap;    
  overflow: hidden;    
  text-overflow: ellipsis;    
  padding: 2px 0;    
}    
    
/* 表格单元格内边距优化，让内容更舒展 */
::v-deep .el-table td,
::v-deep .el-table th {    
  padding: 12px 8px;    
}    
    
/* 表格边框样式优化，更美观 */
::v-deep .el-table--border th.el-table__cell {    
  border-right: 1px solid #e6e6e6;    
}    
::v-deep .el-table--border td.el-table__cell {    
  border-right: 1px solid #e6e6e6;    
}    
</style>