<template>  
  <div class="club-detail-container" v-if="club != null">  
    <!-- 顶部导航线：与活动页保持一致，红色系强化视觉引导 -->
    <div class="top-divider"></div>  

    <div class="header">  
      <h1 class="title">{{ club.name }}</h1>  
      <!-- <div class="time-wrap">  
        成立时间：  
        <span class="time">{{ club.establishTime }}</span>  
      </div>   -->
    </div>  

    <!-- 社团介绍：保持富文本处理逻辑不变，样式与活动页统一 -->
    <div v-html="processRichText(club.introduce)" class="content"></div>  

    <!-- 加入社团功能区域：统一为活动报名的风格 -->
    <div class="registration-section" v-if="isLoggedIn">
      <div class="section-header">
        <span class="section-label">加入社团</span>
      </div>
      <div class="registration-operation">
        <el-button
          type="primary"
          @click="applyMembership"
          v-if="!isApplied"
          :loading="applying"
          class="custom-btn primary-btn"
        >
          申请加入
        </el-button>
        <el-button
          type="danger"
          @click="cancelApplication"
          v-else
          :loading="cancelling"
          class="custom-btn danger-btn"
        >
          取消申请
        </el-button>
        <div class="registration-info">
          <i class="icon icon-count">👥</i>
          <span>成员人数: {{ memberCount }}</span>
        </div>
      </div>
    </div>  

    <!-- 分隔线：与活动页统一样式 -->
    <div class="section-divider"></div>  
  </div>  
</template>  

<script>  
const OK = 200;  

export default {  
  data() {  
    return {  
      club: {},  
      isApplied: false,        // 对应活动页的isRegistered
      memberCount: 0,          // 对应活动页的registrationCount
      applying: false,         // 对应活动页的registering
      cancelling: false,       // 与活动页保持一致
      applicationId: null,     // 对应活动页的registrationId
      userId: null,  
      isUserInfoLoaded: false  
    };  
  },  
  computed: {  
    isLoggedIn() {  
      return this.isUserInfoLoaded && !!this.userId && this.userId !== undefined;  
    }  
  },  
  methods: {  
    get() {  
      var num = this.$route.params.num;  
      this.$axios.get('/api/clubs/' + num).then(res => {  
        if (res.data.code == OK) {  
          this.club = res.data.data;  
          this.getMemberCount();  
          if (this.isLoggedIn) {  
            this.checkApplicationStatus();  
          }  
        } else {  
          this.$layer.alert(res.data.data || '获取社团详情失败');  
        }  
      }).catch(err => {  
        this.$layer.alert('网络错误，请重试');  
      });  
    },  

    // 富文本处理：保持与活动页完全一致的逻辑
    processRichText(content) {  
      if (!content) return '';  
      const imgReg = /<img([^>]*?)>/gi;  
      let processed = content.replace(imgReg, (match) => {  
        const forceStyle = 'max-width:100% !important;height:auto !important;display:block !important;margin:24px auto !important;max-height:800px !important;object-fit:contain !important;border-radius:8px !important;box-shadow:0 2px 12px rgba(0,0,0,0.08) !important;';  
        return match.includes('style=')  
          ? match.replace(/style="([^"]*)"/i, (s, old) => `style="${old};${forceStyle}"`)  
          : match.replace('<img', `<img style="${forceStyle}"`);  
      });  
      // 新增：与活动页统一的列表、引用、表格样式处理
      processed = processed.replace(/<ul([^>]*?)>/gi, '<ul class="rich-ul"$1>');  
      processed = processed.replace(/<ol([^>]*?)>/gi, '<ol class="rich-ol"$1>');  
      processed = processed.replace(/<blockquote([^>]*?)>/gi, '<blockquote class="rich-blockquote"$1>');  
      processed = processed.replace(/<table([^>]*?)>/gi, '<table class="rich-table"$1>');  
      return processed;  
    },  

    // 检查申请状态：逻辑不变，保持与活动页查询风格一致
    checkApplicationStatus() {  
      if (!this.isLoggedIn) return;  
      this.$axios.get(`/api/clubMembers/user/${this.userId}`)  
        .then(res => {  
          if (res.data.code === 200) {  
            const applications = res.data.data;  
            const currentApplication = applications.find(a => a.clubId === this.club.num);  
            this.isApplied = !!currentApplication;  
            this.applicationId = currentApplication ? currentApplication.id : null;  
          }  
        }).catch(err => {  
          console.error('查询申请状态失败：', err);  
        });  
    },  

    // 申请加入：保持逻辑不变，交互提示与活动页一致
    applyMembership() {  
      if (!this.isLoggedIn) {  
        this.$message.error('请先登录');  
        return;  
      }  
        
      if (!this.userId || this.userId === undefined || this.userId === 'undefined') {  
        this.$message.error('用户信息异常，请重新登录');  
        return;  
      }  
        
      this.applying = true;  
        
      const formData = new FormData();  
      formData.append('clubId', this.club.num.toString());  
      formData.append('userId', this.userId.toString());  
        
      this.$axios.post('/api/clubMembers', formData)  
        .then(res => {  
          if (res.data.code === 200) {  
            this.$message.success('申请成功');  
            this.isApplied = true;  
            this.applicationId = res.data.data.id;  
            this.getMemberCount();  
          } else {  
            this.$message.error(res.data.msg || '申请失败');  
          }  
        }).catch(err => {  
          this.$message.error('网络错误，申请失败');  
          console.error('申请失败：', err);  
        }).finally(() => {  
          this.applying = false;  
        });  
    },  

    // 取消申请：逻辑不变，与活动页取消报名风格一致
    cancelApplication() {  
      if (!this.applicationId) {  
        this.$message.error('无效的申请ID');  
        return;  
      }  
        
      this.cancelling = true;  
      this.$axios.delete(`/api/clubMembers/${this.applicationId}`)  
        .then(res => {  
          if (res.data.code === 200) {  
            this.$message.success('取消申请成功');  
            this.isApplied = false;  
            this.applicationId = null;  
            this.getMemberCount();  
          } else {  
            this.$message.error(res.data.msg || '取消失败');  
          }  
        }).catch(err => {  
          this.$message.error('网络错误，取消失败');  
        }).finally(() => {  
          this.cancelling = false;  
        });  
    },  

    // 获取成员人数：与活动页获取报名人数逻辑一致
    getMemberCount() {  
      this.$axios.get(`/api/clubMembers/count/${this.club.num}`)  
        .then(res => {  
          if (res.data.code === 200) {  
            this.memberCount = res.data.data;  
          }  
        }).catch(err => {  
          console.error('获取成员人数失败：', err);  
        });  
    },  

    // 获取用户ID：保持原有逻辑不变
    getUserId() {  
      try {  
        const userInfoStr = localStorage.getItem('userInfo');  
        if (!userInfoStr) {  
          this.userId = null;  
          this.isUserInfoLoaded = true;  
          return null;  
        }  
          
        const userInfo = JSON.parse(userInfoStr);  
        if (!userInfo || !userInfo.id) {  
          this.userId = null;  
          this.isUserInfoLoaded = true;  
          return null;  
        }  
          
        this.userId = parseInt(userInfo.id);  
        this.isUserInfoLoaded = true;  
        return this.userId;  
      } catch (e) {  
        console.error('解析用户信息失败：', e);  
        this.userId = null;  
        this.isUserInfoLoaded = true;  
        return null;  
      }  
    }  
  },  
  created() {  
    this.getUserId();  
    this.$nextTick(() => {  
      this.get();  
    });  
  },  
  watch: {  
    '$route'() {  
      this.getUserId();  
      this.$nextTick(() => {  
        this.get();  
      });  
    }  
  }  
};  
</script>  

<style scoped>  
/* 基础样式：与活动页完全统一 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "思源黑体 CN", "Source Han Sans CN", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif;
}

/* 容器样式：与活动页一致的宽高、间距、阴影 */
.club-detail-container {  
  max-width: 900px;  
  margin: 40px auto;  
  padding: 48px 60px;  
  background-color: #fff;  
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);  
  border-radius: 16px;  
  line-height: 1.5;  
}  

/* 顶部导航线：统一为活动页的红色系 */
.top-divider {  
  width: 60px;  
  height: 4px;  
  background-color: #9a0e14;  
  margin-bottom: 24px;  
  border-radius: 2px;  
}  

/* 头部区域：与活动页统一风格 */
.header {  
  margin-bottom: 40px;  
  border-bottom: 2px solid #9a0e14;  
}  

.title {  
  font-size: 36px;  
  font-weight: 700;  
  color: #1a1a1a;  
  line-height: 1.4;  
  letter-spacing: -0.8px;  
  margin-bottom: 16px;  
}  

.time-wrap {  
  text-align: left !important;  
  font-weight: 500;  
  color: #4a5568;  
  font-size: 14px;  
}  

.time {  
  color: #606266;  
  font-weight: 500;  
}  

/* 正文区：与活动页完全统一的富文本样式 */
.content {  
  text-align: left !important;  
  font-size: 18px;  
  color: #333;  
  line-height: 2.0;  
  letter-spacing: 0.5px;  
  text-indent: 2em;  
  margin-bottom: 48px;  
}  

.content > * {  
  margin-bottom: 24px !important;  
}  

/* 富文本内部样式统一（与活动页一致） */
.content .rich-ul {  
  padding-left: 2.5em;  
  list-style-type: disc;  
}  

.content .rich-ol {  
  padding-left: 2.5em;  
  list-style-type: decimal;  
}  

.content .rich-ul li, .content .rich-ol li {  
  margin-bottom: 8px !important;  
}  

.content .rich-blockquote {  
  border-left: 4px solid #9a0e14;  
  padding: 16px 24px;  
  background-color: #faf6f6;  
  border-radius: 0 4px 4px 0;  
  font-style: italic;  
  color: #555 !important;  
}  

.content .rich-table {  
  width: 100% !important;  
  border-collapse: collapse;  
  margin: 32px auto !important;  
}  

.content .rich-table th, .content .rich-table td {  
  border: 1px solid #eee !important;  
  padding: 12px 16px !important;  
  text-align: center !important;  
}  

.content .rich-table th {  
  background-color: #f8f8f8 !important;  
  font-weight: 600 !important;  
}  

.content strong {  
  font-weight: 600 !important;  
  color: #9a0e14 !important;  
}  

.content a {  
  color: #9a0e14 !important;  
  text-decoration: underline !important;  
  text-underline-offset: 4px !important;  
}  

.content a:hover {  
  color: #7c0a10 !important;  
  text-decoration: none !important;  
}  

/* 申请区域：完全复用活动报名区样式 */
.registration-section {  
  background-color: #faf6f6;  
  border-radius: 8px;  
  padding: 20px;  
  margin-bottom: 48px;  
  border-left: 4px solid #9a0e14;  
}  

.section-header {  
  margin-bottom: 16px;  
}  

.section-label {  
  font-size: 16px;  
  font-weight: 600;  
  color: #9a0e14;  
}  

.registration-operation {  
  display: flex;  
  align-items: center;  
  gap: 24px;  
  flex-wrap: wrap;  
  justify-content: center;  
}  

.custom-btn {  
  border-radius: 8px !important;  
  padding: 8px 24px !important;  
  font-size: 16px !important;  
  transition: all 0.3s !important;  
}  

.primary-btn {  
  background-color: #e5333c !important;  
  border-color: #e5333c !important;  
}  

.primary-btn:hover {  
  background-color: #7c0a10 !important;  
  border-color: #7c0a10 !important;  
}  

.danger-btn {  
  background-color: #fef7f8 !important;  
  color: #e5333c !important;  
  border-color: #fb3445 !important;  
}  

.danger-btn:hover {  
  background-color: #fdf2f3 !important;  
  color: #7c0a10 !important;  
  border-color: #fcf1f2 !important;  
}  

.registration-info {  
  display: flex;  
  align-items: center;  
  gap: 8px;  
  font-size: 14px;  
  color: #666;  
}  

/* 分隔线：与活动页统一样式 */
.section-divider {  
  height: 1px;  
  background-color: #f0f0f0;  
  margin: 32px 0;  
}  

/* 响应式适配：完全对齐活动页的适配逻辑 */
@media (max-width: 768px) {  
  .club-detail-container {  
    padding: 32px 24px;  
    margin: 20px 16px;  
    border-radius: 12px;  
  }  

  .top-divider {  
    width: 40px;  
    margin-bottom: 16px;  
  }  

  .title {  
    font-size: 28px;  
    letter-spacing: -0.5px;  
  }  

  .content {  
    font-size: 17px;  
    line-height: 1.9;  
    text-indent: 1.5em;  
    margin-bottom: 32px;  
  }  

  .registration-section {  
    padding: 16px;  
    margin-bottom: 32px;  
  }  

  .registration-operation {  
    gap: 16px;  
  }  

  .custom-btn {  
    width: 100%;  
  }  
}  

@media (max-width: 480px) {  
  .title {  
    font-size: 24px;  
  }  

  .content {  
    font-size: 16px;  
    line-height: 1.8;  
    text-indent: 0;  
  }  

  .registration-operation {  
    flex-direction: column;  
    align-items: stretch;  
  }  
}  
</style>