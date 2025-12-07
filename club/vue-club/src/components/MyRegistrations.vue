<template>  
  <div class="my-registrations container">  
    <div class="header">  
      <h2>我的报名记录</h2>  
    </div>  
      
    <!-- 表格自适应优化：添加width="100%"，统一居中对齐，优化列宽设置 -->
    <el-table 
      :data="registrationData" 
      stripe 
      border 
      v-loading="loading"
      width="100%"
      :header-cell-style="{ 'text-align': 'center' }"
      :cell-style="{ 'text-align': 'center' }"
    >  
      <el-table-column 
        prop="activityName" 
        label="活动名称" 
        min-width="180"  
      >  
        <template slot-scope="scope">  
          <router-link 
            :to="`/activities/${scope.row.activityId}`"
            class="activity-link"
          >  
            {{ scope.row.activityName || '活动名称获取中...' }}  
          </router-link>  
        </template>  
      </el-table-column>  
        
      <el-table-column 
        prop="registrationTime" 
        label="报名时间" 
        min-width="160"  
      >  
        <template slot-scope="scope">  
          {{ formatDate(scope.row.registrationTime) }}  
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
        prop="userName" 
        label="报名人" 
        min-width="120"  
      ></el-table-column>  
        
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
            @click="cancelRegistration(scope.row)"  
          >  
            取消报名  
          </el-button>  
          <span v-else-if="scope.row.status === 1" class="success-text">已通过</span>  
          <span v-else-if="scope.row.status === 2" class="danger-text">已拒绝</span>  
        </template>  
      </el-table-column>  
    </el-table>  
      
    <!-- 空状态优化：启用并美化样式 -->
    <!-- <div class="empty-tip" v-if="!loading && registrationData.length === 0">  
      <p>暂无报名记录</p>  
      <router-link to="/activities" class="link-btn">去活动列表看看</router-link>  
    </div>   -->
  </div>  
</template>  
  
<script>  
const OK = 200;  
  
export default {  
  name: 'MyRegistrations',  
  data() {  
    return {  
      registrationData: [],  
      loading: false,  
      userId: null  
    };  
  },  
    
  methods: {  
    // 获取用户报名记录  
    getMyRegistrations() {  
      if (!this.userId) {  
        this.$message.warning('请先登录');  
        this.$router.push('/login');  
        return;  
      }  
        
      this.loading = true;  
      this.$axios.get(`/api/activityRegistrations/user/${this.userId}`)  
        .then(res => {  
          if (res.data.code === OK) {  
            this.registrationData = res.data.data || [];  
            // 获取活动详细信息  
            this.getActivityDetails();  
          } else {  
            this.$message.error(res.data.msg || '获取报名记录失败');  
          }  
        })  
        .catch(error => {  
          console.error('获取报名记录失败:', error);  
          this.$message.error('网络错误，请稍后重试');  
        })  
        .finally(() => {  
          this.loading = false;  
        });  
    },  
      
    // 获取活动详细信息  
    getActivityDetails() {  
      const promises = this.registrationData.map(registration => {  
        return this.$axios.get(`/api/activities/${registration.activityId}`)  
          .then(res => {  
            if (res.data.code === OK) {  
              registration.activityName = res.data.data.activityName;  
            }  
          })  
          .catch(() => {  
            registration.activityName = '活动已删除';  
          });  
      });  
        
      Promise.all(promises).then(() => {  
        // 强制更新视图  
        this.$forceUpdate();  
      });  
    },  
      
    // 取消报名  
    cancelRegistration(registration) {  
      this.$confirm('确定要取消报名吗？', '提示', {  
        confirmButtonText: '确定',  
        cancelButtonText: '取消',  
        type: 'warning'  
      }).then(() => {  
        this.$axios.delete(`/api/activityRegistrations/${registration.id}`)  
          .then(res => {  
            if (res.data.code === OK) {  
              this.$message.success('取消报名成功');  
              this.getMyRegistrations(); // 刷新列表  
            } else {  
              this.$message.error(res.data.msg || '取消失败');  
            }  
          })  
          .catch(error => {  
            console.error('取消报名失败:', error);  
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
    this.getMyRegistrations();  
  }  
};  
</script>  
  
<style scoped>  
.my-registrations {  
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
  
/* 空状态样式优化：添加背景、圆角，提升视觉体验 */
.empty-tip {  
  text-align: center;  
  padding: 80px 0;  
  color: #999;  
  background-color: #fafafa;  
  border-radius: 8px;  
  margin-top: 20px;  
}  
  
/* 按钮样式优化：hover效果更流畅 */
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
  
/* 状态文本样式优化：添加背景色和圆角，视觉更清晰 */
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
  
/* 链接基础样式统一 */
a {  
  color: #409EFF;  
  text-decoration: none;  
}  
  
a:hover {  
  text-decoration: underline;  
}  
  
/* 活动名称链接优化：防止文字溢出，保持布局稳定 */
.activity-link {  
  display: inline-block;  
  max-width: 100%;  
  white-space: nowrap;  
  overflow: hidden;  
  text-overflow: ellipsis;  
  padding: 2px 0;  
}  
  
/* 表格样式优化：增加内边距，美化边框 */
::v-deep .el-table td,
::v-deep .el-table th {  
  padding: 12px 8px;  
}  
  
::v-deep .el-table--border th.el-table__cell {  
  border-right: 1px solid #e6e6e6;  
}  

::v-deep .el-table--border td.el-table__cell {  
  border-right: 1px solid #e6e6e6;  
}  

/* 适配小屏幕时的表格滚动优化 */
::v-deep .el-table__body-wrapper {  
  min-height: 100px;  
}  
</style>