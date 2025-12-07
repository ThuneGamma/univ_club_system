<template>  
  <div>  
    <h2>{{ activityName }} - 报名管理</h2>  
    <el-table 
      :data="registrationData" 
      stripe 
      border 
      style="width: 100%" 
      :header-cell-style="{textAlign: 'center'}"
      :table-layout="'auto'" 
    >  
      <el-table-column 
        prop="id" 
        label="报名ID" 
        min-width="80"  
        align="center"
      ></el-table-column>  
      <el-table-column 
        prop="userId" 
        label="用户ID" 
        min-width="100" 
        align="center"
      ></el-table-column>  
      <el-table-column 
        prop="userName" 
        label="用户姓名" 
        min-width="120" 
        align="center"
      ></el-table-column>  
      <el-table-column 
        prop="registrationTime" 
        label="报名时间" 
        min-width="180"  
        align="center"
      ><template slot-scope="scope">
        {{ formatDateTime(scope.row.registrationTime) }}
       </template>
      </el-table-column>  
      <el-table-column 
        prop="status" 
        label="状态" 
        min-width="100" 
        align="center"
      >  
        <template slot-scope="scope">  
          <el-tag :type="getStatusType(scope.row.status)">  
            {{ getStatusText(scope.row.status) }}  
          </el-tag>  
        </template>  
      </el-table-column>  
      <el-table-column 
        label="操作" 
        width="260"  
        align="center"
        fixed="right"  
      >  
        <template slot-scope="scope">  
          <el-button   
            v-if="scope.row.status === 0"   
            type="success"   
            size="mini"   
            @click="approveRegistration(scope.row)"
            style="margin-right: 10px;"  
          >  
            通过  
          </el-button>  
          <el-button   
            v-if="scope.row.status === 0"   
            type="danger"   
            size="mini"   
            @click="rejectRegistration(scope.row)"
            style="margin-right: 10px;"  
          >  
            拒绝  
          </el-button>  
          <el-button   
            type="danger"   
            size="mini"   
            @click="deleteRegistration(scope.row)"  
          >  
            删除  
          </el-button>  
        </template>  
      </el-table-column>  
    </el-table>  
    <el-button @click="goBack" style="margin-top: 20px;">返回活动列表</el-button>  
  </div>  
</template>  
  
<script>  
const OK = 200;  
export default {  
  data() {  
    return {  
      activityId: null,  
      activityName: '',  
      registrationData: []  
    };  
  },  
  methods: {  
    formatDateTime(time) {
        if (!time) return '-';
        // 处理时间戳（如果是13位数字）
        if (typeof time === 'number' && time.toString().length === 13) {
        time = new Date(time - 8 * 60 * 60 * 1000);
        } else if (typeof time === 'string') {
        time = new Date(time);
        }
        // 格式化：年-月-日 时:分:秒
        return time.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
        });
    },
    getRegistrations() {  
      this.$axios.get(`/api/activityRegistrations/activity/${this.activityId}`).then(res => {  
        if (res.data.code === OK) {  
          this.registrationData = res.data.data;  
        }  
      });  
    },  
    approveRegistration(registration) {  
      this.updateRegistrationStatus(registration.id, 1);  
    },  
    rejectRegistration(registration) {  
      this.updateRegistrationStatus(registration.id, 2);  
    },  
    updateRegistrationStatus(id, status) {  
      this.$axios.put(`/api/activityRegistrations/${id}`, { status }).then(res => {  
        if (res.data.code === OK) {  
          this.$message.success('状态更新成功');  
          this.getRegistrations();  
        }  
      });  
    },  
    deleteRegistration(registration) {  
      this.$confirm('确定删除该报名记录?', '提示', {  
        confirmButtonText: '确定',  
        cancelButtonText: '取消',  
        type: 'warning'  
      }).then(() => {  
        this.$axios.delete(`/api/activityRegistrations/${registration.id}`).then(res => {  
          if (res.data.code === OK) {  
            this.$message.success('删除成功');  
            this.getRegistrations();  
          }  
        });  
      });  
    },  
    getStatusType(status) {  
      const types = { 0: 'info', 1: 'success', 2: 'danger' };  
      return types[status] || 'info';  
    },  
    getStatusText(status) {  
      const texts = { 0: '待审核', 1: '已通过', 2: '已拒绝' };  
      return texts[status] || '未知';  
    },  
    goBack() {  
      this.$router.push({ name: 'ActivityList' });  
    }  
  },  
  created() {  
    this.activityId = this.$route.query.activityId;  
    this.activityName = this.$route.query.activityName;  
    this.getRegistrations();  
  }  
};  
</script>  

<style scoped>  
/* 可选：优化表格单元格内边距，让内容更舒展 */  
::v-deep .el-table td,  
::v-deep .el-table th {  
  padding: 12px 8px;  
}  

/* 优化固定列样式，避免边框问题 */  
::v-deep .el-table__fixed-right {  
  height: 100% !important;  
  box-shadow: -2px 0 6px rgba(0, 0, 0, 0.05);  
}  
</style>