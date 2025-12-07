<template>
  <div>
    <h2>{{ clubName }} - 成员管理</h2>
    <el-table
      :data="memberData"
      stripe
      border
      style="width: 100%"
      :header-cell-style="{ textAlign: 'center' }"
      :table-layout="'auto'"
    >
      <el-table-column
        prop="id"
        label="申请ID"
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
        prop="applyTime"
        label="申请时间"
        min-width="180"
        align="center"
      >
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.applyTime) }}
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
            @click="approveMember(scope.row)"
            style="margin-right: 10px;"
          >
            通过
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            type="danger"
            size="mini"
            @click="rejectMember(scope.row)"
            style="margin-right: 10px;"
          >
            拒绝
          </el-button>
          <el-button
            type="danger"
            size="mini"
            @click="deleteMember(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-button @click="goBack" style="margin-top: 20px;">返回社团列表</el-button>
  </div>
</template>

<script>
import { put } from '@/util/axios';  
const OK = 200;
export default {
  name: 'ClubMemberManage',
  data() {
    return {
      clubId: null,
      clubName: '',
      memberData: []
    };
  },
  methods: {
    formatDateTime(time) {
      // Debug：打印时间原始值
      console.log('时间原始值：', time);
      if (!time) return '-';
      // 处理时间戳（如果是13位数字）
      if (typeof time === 'number' && time.toString().length === 13) {
        time = new Date(time - 8 * 60 * 60 * 1000);
      } else if (typeof time === 'string') {
        time = new Date(time);
      }
      // 格式化：年-月-日 时:分:秒
      const formatted = time.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      });
      // Debug：打印格式化后的值
      console.log('格式化后时间：', formatted);
      return formatted;
    },
    getMembers() {
      // Debug：打印请求参数和URL
      console.log('请求社团ID：', this.clubId);
      const requestUrl = `/api/clubMembers/club/${this.clubId}`;
      console.log('请求URL：', requestUrl);

      this.$axios.get(requestUrl)
        .then(res => {
          // Debug：打印完整响应数据
          console.log('获取成员列表响应：', res);
          if (res.data.code === OK) {
            this.memberData = res.data.data;
            // Debug：打印后端返回的成员数据
            console.log('后端返回成员数据：', this.memberData);
            // 检查数据结构是否匹配表格prop
            if (this.memberData.length > 0) {
              console.log('第一条成员数据结构：', this.memberData[0]);
            } else {
              this.$message.info('该社团暂无成员报名');
            }
          } else {
            this.$message.error(`获取成员失败：${res.data.msg || '未知错误'}`);
          }
        })
        .catch(err => {
          // Debug：打印请求错误详情
          console.error('获取成员列表错误：', err);
          this.$message.error('请求失败，请检查接口配置或网络');
        });
    },
    approveMember(member) {
      console.log('通过成员申请：', member);
      this.updateMemberStatus(member.id, 1);
    },
    rejectMember(member) {
      console.log('拒绝成员申请：', member);
      this.updateMemberStatus(member.id, 2);
    },
    updateMemberStatus(id, status) {  
        console.log(`更新成员ID ${id} 状态为：${status}`);  
        put(`/api/clubMembers/${id}`, status)  
            .then(res => {  
                console.log('更新状态响应：', res);  
                if (res.data.code === OK) {  
                    this.$message.success('状态更新成功');  
                    this.getMembers();  
                } else {  
                    this.$message.error(`状态更新失败：${res.data.msg}`);  
                }  
            })  
            .catch(err => {  
                console.error('更新状态错误：', err);  
                this.$message.error('状态更新失败');  
            });  
    },
    deleteMember(member) {
      console.log('删除成员：', member);
      this.$confirm('确定删除该成员记录?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.delete(`/api/clubMembers/${member.id}`)
          .then(res => {
            console.log('删除成员响应：', res);
            if (res.data.code === OK) {
              this.$message.success('删除成功');
              this.getMembers();
            } else {
              this.$message.error(`删除失败：${res.data.msg}`);
            }
          })
          .catch(err => {
            console.error('删除成员错误：', err);
            this.$message.error('删除失败');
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
      this.$router.push({ name: 'ClubList' });
    }
  },
  created() {
    // Debug：打印完整路由信息（关键！查看参数名是否正确）
    console.log('完整路由信息：', this.$route);
    console.log('路由query参数：', this.$route.query);
    console.log('路由params参数：', this.$route.params);

    // 方式1：从query获取（URL带?clubId=xxx）- 优先推荐
    this.clubId = this.$route.query.clubId;
    this.clubName = this.$route.query.clubName;

    // 方式2：如果是从params获取（URL带/memberManage/xxx），解开下面注释并注释上面2行
    // this.clubId = this.$route.params.clubId;
    // this.clubName = this.$route.params.clubName;

    // Debug：打印获取到的clubId和clubName
    console.log('获取到的clubId：', this.clubId);
    console.log('获取到的clubName：', this.clubName);

    // 严格参数校验（解决参数名错误/缺失问题）
    if (!this.clubId) {
      this.$message.error('Debug：未获取到clubId！请检查跳转时的参数名是否正确');
      setTimeout(() => this.goBack(), 2000);
      return;
    }

    // 转换clubId为数字（避免字符串类型导致后端查询失败）
    this.clubId = Number(this.clubId);
    if (isNaN(this.clubId)) {
      this.$message.error(`Debug：clubId格式错误！当前值为${this.$route.query.clubId}，需为数字`);
      setTimeout(() => this.goBack(), 2000);
      return;
    }

    // 校验通过，请求数据
    this.getMembers();
  },
  mounted() {
    // Debug：组件挂载后再次确认参数
    console.log('组件挂载后clubId：', this.clubId);
  }
};
</script>

<style scoped>
::v-deep .el-table td,
::v-deep .el-table th {
  padding: 12px 8px;
}
</style>