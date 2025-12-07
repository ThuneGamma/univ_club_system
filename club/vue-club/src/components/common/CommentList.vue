<template>    
  <div class="comment-list">
    <h3>评论 ({{ comments.length }})</h3>    
      
    <div class="comment-input" v-if="userId">    
      <el-input    
        type="textarea"    
        :rows="1"    
        placeholder="写下你的评论..."    
        v-model="newComment"    
      ></el-input>    
      <el-button     
        type="primary"     
        size="small"     
        @click="submitComment"    
        :loading="submitting"    
        style="margin-top: 10px;margin-bottom: 10px;"    
      >    
        发表评论    
      </el-button>    
    </div>    
      
    <div class="comments" v-if="comments.length > 0">    
      <div class="comment-item" v-for="comment in comments" :key="comment.id">    
        <div class="comment-header">    
          <span class="username">{{ comment.user.name || comment.user.account }}</span>    
          <span class="time">{{ formatDate(comment.createTime) }}</span>    
        </div>    
        <div class="comment-content">{{ comment.content }}</div>    
            
        <div class="replies" v-if="comment.replies && comment.replies.length > 0">    
          <div class="reply-item" v-for="reply in comment.replies" :key="reply.id">    
            <span class="username">{{ reply.user.name || reply.user.account }}</span>    
            <span class="time">{{ formatDate(reply.createTime) }}</span>    
            <div class="reply-content">{{ reply.content }}</div>    
          </div>    
        </div>    
            
        <div class="comment-actions" v-if="userId">    
          <el-button size="mini" @click="showReplyInput(comment.id)">回复</el-button>    
        </div>    
            
        <div class="reply-input" v-if="replyInputVisible[comment.id]">    
          <el-input    
            type="textarea"    
            :rows="2"    
            placeholder="回复评论..."    
            v-model="replyContent[comment.id]"    
          ></el-input>    
          <el-button     
            type="primary"     
            size="mini"     
            @click="submitReply(comment.id)"    
            style="margin-top: 5px;"    
          >    
            回复    
          </el-button>    
        </div>    
      </div>    
    </div>    
      
    <div class="no-comments" v-else-if="comments.length === 0">    
      暂无评论，快来发表第一条评论吧！    
    </div>   
    
    
  </div>    
</template>
  
<script>  
const OK = 200;  
  
export default {  
  name: 'CommentList',  
  props: {  
    targetType: {  
      type: String,  
      required: true  
    },  
    targetId: {  
      type: Number,  
      required: true  
    }  
  }, 
  watch: {  
    targetId: {  
      immediate: true,  
      handler(newVal) {  
        if (newVal) {  
          this.getComments();  
        }  
      }  
    }  
  },
  data() {  
    return {  
      comments: [],  
      newComment: '',  
      submitting: false,  
      replyContent: {},  
      replyInputVisible: {},  
      userId: null  
    };  
  },  
  methods: {  
    getComments() {  
      if (!this.targetId) {  
        console.error('targetId is undefined');  
        return;  
      }  
      this.$axios.get(`/api/comments/${this.targetType}/${this.targetId}`)  
        .then(res => {  
          if (res.data.code === OK) {  
            this.comments = res.data.data || [];  
          }  
        });  
    },  
      
    submitComment() {  
      if (!this.newComment.trim()) {  
        this.$message.warning('请输入评论内容');  
        return;  
      }  
        
      this.submitting = true;  
      const token = localStorage.getItem('token');  
      this.$axios.post('/api/comments?token=' + token, {  
        content: this.newComment,  
        targetType: this.targetType,  
        targetId: this.targetId  
      }).then(res => {  
        if (res.data.code === OK) {  
          this.$message.success('评论发表成功');  
          this.newComment = '';  
          this.getComments();  
        } else {  
          this.$message.error(res.data.msg || '发表失败');  
        }  
      }).finally(() => {  
        this.submitting = false;  
      });  
    },  
      
    showReplyInput(commentId) {  
      this.$set(this.replyInputVisible, commentId, true);  
    },  
      
    submitReply(parentId) {  
      const content = this.replyContent[parentId];  
      if (!content || !content.trim()) {  
        this.$message.warning('请输入回复内容');  
        return;  
      }  
        
      const token = localStorage.getItem('token');  
      this.$axios.post('/api/comments?token=' + token, {  
        content: content,  
        targetType: this.targetType,  
        targetId: this.targetId,  
        parentId: parentId  
      }).then(res => {  
        if (res.data.code === OK) {  
          this.$message.success('回复成功');  
          this.$set(this.replyContent, parentId, '');  
          this.$set(this.replyInputVisible, parentId, false);  
          this.getComments();  
        }  
      });  
    },  
      
    formatDate(dateStr) {  
      if (!dateStr) return '';  
      // 1. 解析 UTC 时间（无时区标识的字符串，手动按 UTC 处理）
      const date = new Date(dateStr); 
      // 2. 给 UTC 时间加 8 小时（转为东八区）
      const east8Date = new Date(date.getTime() - 8 * 60 * 60 * 1000); 
      // 3. 格式化显示
      return east8Date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      });  
    },
      
    getUserId() {  
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');  
      this.userId = userInfo.id;  
    },
  },  
  created() {  
    this.getUserId();   
    this.getComments();
  }  
};  
</script>  
  
<style scoped>    
.comment-list {    
  margin-top: 30px;    
  padding: 20px;    
  background: #f9f9f9;    
  border-radius: 4px;    
}    

.comment-list h3 {  
  margin-bottom: 25px; /* 增加标题下方间距 */  
}    
    
.comment-item {    
  margin-bottom: 20px;    
  padding: 15px;    
  background: white;    
  border-radius: 4px;    
  text-align: left; 
}    
    
.comment-header {    
  margin-bottom: 10px;    
  text-align: left; 
}    
    
.username {    
  font-weight: bold;    
  color: #409EFF;    
  margin-right: 10px;    
  text-align: left; 
}    
    
.time {    
  color: #999;    
  font-size: 12px;    
  text-align: left; 
}    
    
.comment-content {    
  margin-bottom: 10px;    
  line-height: 1.6;    
  text-align: left; 
}    
    
.replies {    
  margin-left: 30px;    
  padding-left: 15px;    
  border-left: 2px solid #eee;    
}    
    
.reply-item {  
  margin-bottom: 15px; /* 增加回复项之间的间距 */  
  padding: 12px; /* 增加内边距 */  
  background: #f5f5f5;  
  border-radius: 4px;  
  text-align: left;  
}  
  
.reply-item .username {  
  margin-bottom: 8px; /* 用户名和内容之间增加间距 */  
  display: block; /* 让用户名独占一行 */  
}  
  
.reply-item .time {  
  margin-bottom: 6px; /* 时间和内容之间增加间距 */  
  display: block; /* 让时间独占一行 */  
}  
    
.comment-actions {    
  margin-top: 10px;    
  text-align: left; 
}    
    
.reply-input {    
  margin-top: 20px;      
  padding: 10px;    
  background: #f5f5f5;    
  border-radius: 4px;    
}    
    
.no-comments {    
  text-align: center;    
  color: #999;    
  padding: 40px 0;    
}    

.latest-activities-section {  
  margin: 2rem 0;  
  padding: 1.5rem;  
  background-color: #f8f9fa;  
  border-radius: 4px;  
}  
  
.latest-activities-title {  
  font-size: 1.125rem;  
  color: #333;  
  font-weight: 600;  
  margin-bottom: 1rem;  
  padding-left: 0.75rem;  
  border-left: 3px solid #9a0e14;  
}  
  
.latest-activities-list {  
  list-style: none;  
  padding: 0;  
  margin: 0;  
}  
  
.latest-activity-item {  
  display: flex;  
  justify-content: space-between;  
  align-items: center;  
  padding: 0.75rem 0;  
  border-bottom: 1px solid #e5e7eb;  
}  
  
.latest-activity-item:last-child {  
  border-bottom: none;  
}  
  
.activity-link {  
  flex: 1;  
  color: #333;  
  text-decoration: none;  
  overflow: hidden;  
  text-overflow: ellipsis;  
  white-space: nowrap;  
  margin-right: 1rem;  
  transition: color 0.3s;  
}  
  
.activity-link:hover {  
  color: #9a0e14;  
}  
  
.activity-time {  
  font-size: 0.875rem;  
  color: #999;  
  white-space: nowrap;  
}

.latest-activities-section {  
  margin: 2rem 0;  
  padding: 1.5rem;  
  background-color: #f8f9fa;  
  border-radius: 4px;  
}  
  
.latest-activities-title {  
  font-size: 1.125rem;  
  color: #333;  
  font-weight: 600;  
  margin-bottom: 1rem;  
  padding-left: 0.75rem;  
  border-left: 3px solid #9a0e14;  
}  
  
.latest-activities-list {  
  list-style: none;  
  padding: 0;  
  margin: 0;  
}  
  
.latest-activity-item {  
  display: flex;  
  justify-content: space-between;  
  align-items: center;  
  padding: 0.75rem 0;  
  border-bottom: 1px solid #e5e7eb;  
}  
  
.latest-activity-item:last-child {  
  border-bottom: none;  
}  
  
.activity-link {  
  flex: 1;  
  color: #333;  
  text-decoration: none;  
  overflow: hidden;  
  text-overflow: ellipsis;  
  white-space: nowrap;  
  margin-right: 1rem;  
  transition: color 0.3s;  
}  
  
.activity-link:hover {  
  color: #9a0e14;  
}  
  
.activity-time {  
  font-size: 0.875rem;  
  color: #999;  
  white-space: nowrap;  
}
</style>