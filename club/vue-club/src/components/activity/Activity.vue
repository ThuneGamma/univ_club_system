<template>
	<div class="activity-detail-container" v-if="activity != null">
		<!-- 顶部导航线：与文章详情页保持一致，强化视觉引导 -->
		<div class="top-divider"></div>

		<div class="header">
			<!-- 活动标题：升级为h1，强化视觉焦点 -->
			<h1 class="title">{{ activity.activityName }}</h1>
			<div class="time-wrap">
				发布时间：
				<span class="time">{{ activity.applyTime }}</span>
			</div>
			<!-- 元信息区：优化布局，添加图标辅助识别 -->
			<!-- <div class="meta-wrap">
				<div class="meta-item time">
					<i class="icon icon-time">📅</i>
					<span class="meta-label">举办时间：</span>
					<span class="meta-value">{{ formatTime(activity.holdTime) }}</span>
				</div>
				<div class="meta-item site">
					<i class="icon icon-site">📍</i>
					<span class="meta-label">举办地点：</span>
					<span class="meta-value">{{ activity.site || '未填写' }}</span>
				</div>
			</div> -->
		</div>

		<!-- 活动介绍：处理富文本样式，与文章正文统一 -->
		<div v-html="processRichText(activity.introduce)" class="content"></div>

		<!-- 报名功能区域：融入整体风格，不违和 -->
		<div class="registration-section" v-if="isLoggedIn && isActivityPreview">
			<div class="section-header">
				<span class="section-label">报名参与</span>
			</div>
			<div class="registration-operation">
				<el-button
					type="primary"
					@click="register"
					v-if="!isRegistered"
					:loading="registering"
					class="custom-btn primary-btn"
				>
					报名参加
				</el-button>
				<el-button
					type="danger"
					@click="cancelRegistration"
					v-else
					:loading="cancelling"
					class="custom-btn danger-btn"
				>
					取消报名
				</el-button>
				<div class="registration-info">
					<i class="icon icon-count">👥</i>
					<span>已报名人数: {{ registrationCount }}</span>
				</div>
			</div>
		</div>

		<!-- 附件/图片展示区：与文章附件区风格统一 -->
		<div class="file-section" v-if="fileList.length > 0">
			<h3 class="section-title">相关附件/图片</h3>
			<div class="file-list">
				<div v-for="file in fileList" :key="file.id" class="file-item">
					<i class="icon" :class="isImage(file.fileName) ? 'icon-image' : 'icon-file'"></i>
					<img
						:src="'http://localhost:8013/fileServer' + file.filePath"
						class="show-image"
						:alt="file.fileName"
						v-if="isImage(file.fileName)"
						loading="lazy"
						@click="previewImage(file)"
					/>
					<div v-else class="file-info">
						<a
							:href="'http://localhost:8013/fileServer' + file.filePath"
							class="file-link"
							target="_blank"
						>
							{{ file.fileName }}
						</a>
						<span class="file-size" v-if="file.fileSize">{{ formatFileSize(file.fileSize) }}</span>
					</div>
				</div>
			</div>
		</div>

		<!-- 最新动态区：优化样式，融入整体 -->
		<div class="latest-activities-section" v-if="latestActivities.length > 0">
			<h3 class="section-title">最新动态</h3>
			<ul class="latest-activities-list">
				<li v-for="activity in latestActivities" :key="activity.id" class="latest-activity-item">
					<router-link :to="{ name: 'Activity', params: { id: activity.id } }" class="activity-link">
						{{ activity.activityName }}
					</router-link>
					<span class="activity-time">{{ formatTime(activity.publishTime) }}</span>
				</li>
			</ul>
		</div>

		<!-- 分隔线：区分内容区与互动区，与文章页一致 -->
		<div class="section-divider"></div>

		<!-- 互动区：评论+分享，布局统一 -->
		<div class="interaction-area">
			<CommentList
				target-type="activity"
				:target-id="activity.id"
			/>
			<div class="share-wrap">
				<Share />
			</div>
		</div>

		<!-- 返回顶部按钮：保持功能一致 -->
		<button class="back-to-top" @click="scrollToTop" v-show="showBackToTop">
			↑
		</button>

		<!-- 图片预览模态框：与文章页一致 -->
		<div class="image-preview" v-if="previewImageUrl" @click="closePreview">
			<img :src="previewImageUrl" alt="预览图片" class="preview-img">
		</div>
	</div>
</template>

<script>
import Share from '@/components/common/Share.vue';
import CommentList from '@/components/common/CommentList.vue';
const OK = 200;

export default {
	data() {
		return {
			activity: {},
			fileList: [],
			latestActivities: [],
			// 报名相关数据
			isRegistered: false,
			registrationCount: 0,
			registering: false,
			cancelling: false,
			registrationId: null,
			userId: null,
			// 新增：图片预览和返回顶部相关
			previewImageUrl: '',
			showBackToTop: false
		};
	},
	components: { Share, CommentList },
	methods: {
		get: function() {
			var id = this.$route.params.id;
			this.$axios.get('/api/activities/' + id).then(res => {
				console.log(res.data);
				if (res.data.code == OK) {
					this.activity = res.data.data;
					this.fileList = this.activity.fileList || [];
					this.getRegistrationCount();
					this.checkRegistrationStatus();
				} else {
					this.$layer.alert(res.data.data || '获取活动详情失败');
				}
			}).catch(err => {
				this.$layer.alert('网络错误，请重试');
				console.error('活动请求失败：', err);
			});
		},

		isImage: function(fileName) {
			const imageExts = ['png', 'jpg', 'jpeg', 'gif', 'webp'];
			const ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
			return imageExts.includes(ext);
		},

		// 新增：富文本处理，与文章页统一
		processRichText(content) {
			if (!content) return '';
			const imgReg = /<img([^>]*?)>/gi;
			// 处理图片样式
			let processed = content.replace(imgReg, (match) => {
				const forceStyle = 'max-width:100% !important;height:auto !important;display:block !important;margin:24px auto !important;max-height:800px !important;object-fit:contain !important;border-radius:8px !important;box-shadow:0 2px 12px rgba(0,0,0,0.08) !important;';
				return match.includes('style=')
					? match.replace(/style="([^"]*)"/i, (s, old) => `style="${old};${forceStyle}"`)
					: match.replace('<img', `<img style="${forceStyle}"`);
			});
			// 处理列表
			processed = processed.replace(/<ul([^>]*?)>/gi, '<ul class="rich-ul"$1>');
			processed = processed.replace(/<ol([^>]*?)>/gi, '<ol class="rich-ol"$1>');
			// 处理引用
			processed = processed.replace(/<blockquote([^>]*?)>/gi, '<blockquote class="rich-blockquote"$1>');
			// 处理表格
			processed = processed.replace(/<table([^>]*?)>/gi, '<table class="rich-table"$1>');
			return processed;
		},

		// 新增：时间格式化，统一显示风格
		formatTime(timeStr) {
			if (!timeStr) return '';
			const date = new Date(timeStr);
			return date.toLocaleDateString('zh-CN', {
				year: 'numeric',
				month: 'long',
				day: 'numeric',
			});
		},

		// 新增：文件大小格式化
		formatFileSize(size) {
			if (!size) return '';
			if (size < 1024) return size + 'B';
			if (size < 1024 * 1024) return (size / 1024).toFixed(1) + 'KB';
			return (size / (1024 * 1024)).toFixed(1) + 'MB';
		},

		// 新增：图片预览
		previewImage(file) {
			this.previewImageUrl = 'http://localhost:8013/fileServer' + file.filePath;
		},
		closePreview() {
			this.previewImageUrl = '';
		},

		// 新增：返回顶部
		scrollToTop() {
			window.scrollTo({ top: 0, behavior: 'smooth' });
		},

		// 新增：监听滚动，控制返回顶部按钮
		handleScroll() {
			this.showBackToTop = window.scrollY > 500;
		},

		// 原有报名相关方法（保持不变，优化错误提示）
		checkRegistrationStatus() {
			if (!this.userId) return;
			this.$axios.get(`/api/activityRegistrations/user/${this.userId}`)
				.then(res => {
					if (res.data.code === 200) {
						const registrations = res.data.data;
						const currentRegistration = registrations.find(r => r.activityId === this.activity.id);
						this.isRegistered = !!currentRegistration;
						this.registrationId = currentRegistration ? currentRegistration.id : null;
					}
				}).catch(err => {
					console.error('查询报名状态失败：', err);
				});
		},

		register() {
			this.registering = true;
			this.$axios.post('/api/activityRegistrations', null, {
				params: {
					activityId: this.activity.id,
					userId: this.userId
				}
			}).then(res => {
				if (res.data.code === 200) {
					this.$message.success('报名成功');
					this.isRegistered = true;
					this.registrationId = res.data.data.id;
					this.getRegistrationCount();
				} else {
					this.$message.error(res.data.msg || '报名失败');
				}
			}).catch(err => {
				this.$message.error('网络错误，报名失败');
				console.error('报名失败：', err);
			}).finally(() => {
				this.registering = false;
			});
		},

		cancelRegistration() {
			this.cancelling = true;
			this.$axios.delete(`/api/activityRegistrations/${this.registrationId}`)
				.then(res => {
					if (res.data.code === 200) {
						this.$message.success('取消报名成功');
						this.isRegistered = false;
						this.registrationId = null;
						this.getRegistrationCount();
					} else {
						this.$message.error(res.data.msg || '取消报名失败');
					}
				}).catch(err => {
					this.$message.error('网络错误，取消报名失败');
					console.error('取消报名失败：', err);
				}).finally(() => {
					this.cancelling = false;
				});
		},

		getRegistrationCount() {
			this.$axios.get(`/api/activityRegistrations/count/${this.activity.id}`)
				.then(res => {
					if (res.data.code === 200) {
						this.registrationCount = res.data.data;
					}
				}).catch(err => {
					console.error('获取报名人数失败：', err);
				});
		},

		getUserId() {
			const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
			this.userId = userInfo.id;
			return this.userId;
		},

		getLatestActivities() {
			this.$axios.get('/api/activities/top/2')
				.then(res => {
					console.log('最新动态接口响应：', res.data);
					this.latestActivities = res.data.data.activityList || [];
					console.log('赋值后的 latestActivities：', this.latestActivities);
				})
				.catch(err => {
					console.error('最新动态接口请求失败：', err);
				});
		}
	},
	created() {
		this.getUserId();
		this.get();
		this.getLatestActivities();
		window.addEventListener('scroll', this.handleScroll);
	},
	beforeUnmount() {
		window.removeEventListener('scroll', this.handleScroll);
	},
	watch: {
		$route(to, from) {
			this.get();
			this.previewImageUrl = ''; // 路由切换关闭预览
		}
	},
	computed: {
		isLoggedIn() {
			return !!this.userId;
		},
		isActivityPreview() {
			return this.activity.activityTypeId === 1;
		}
	}
};
</script>

<style scoped>
/* 基础样式：与文章详情页完全统一 */
* {
	margin: 0;
	padding: 0;
	box-sizing: border-box;
	font-family: "思源黑体 CN", "Source Han Sans CN", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, "Noto Sans", sans-serif;
}

/* 顶部导航线：统一视觉引导 */
.top-divider {
	width: 60px;
	height: 4px;
	background-color: #9a0e14;
	margin-bottom: 24px;
	border-radius: 2px;
}

/* 容器样式：与文章详情页一致 */
.activity-detail-container {
	max-width: 900px;
	margin: 40px auto;
	padding: 48px 60px;
	background-color: #fff;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
	border-radius: 16px;
	line-height: 1.5;
}

/* 头部区域：标题+元信息 */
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

/* 元信息区：优化布局，与文章页一致 */
.meta-wrap {
	display: flex;
	gap: 2.5rem;
	flex-wrap: wrap;
	font-size: 14px;
	color: #666;
	align-items: center;
}

.meta-item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.icon {
	font-size: 16px;
	color: #9a0e14;
}

.meta-label {
	font-weight: 500;
	color: #333;
}

.meta-value {
	color: #555;
}

/* 正文区：与文章页完全统一 */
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

/* 富文本内部样式统一 */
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

/* 报名区：融入整体风格 */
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

/* 附件区：与文章页统一 */
.file-section {
	margin-bottom: 48px;
}

.section-title {
	font-size: 20px;
	font-weight: 600;
	color: #9a0e14;
	margin-bottom: 20px;
	padding-left: 12px;
	border-left: 3px solid #9a0e14;
}

.file-list {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
	gap: 24px;
}

.file-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 8px;
	padding: 16px;
	border-radius: 8px;
	transition: background-color 0.3s;
}

.file-item:hover {
	background-color: #f9f9f9;
}

.icon-file::before {
	content: "📄";
}

.icon-image::before {
	content: "🖼️";
}

.show-image {
	max-width: 100%;
	max-height: 200px;
	height: auto;
	object-fit: contain;
	border-radius: 8px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	transition: all 0.3s;
	cursor: zoom-in;
}

.show-image:hover {
	transform: scale(1.02);
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.file-info {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 4px;
	width: 100%;
	text-align: center;
}

.file-link {
	color: #9a0e14;
	font-weight: 500;
	text-decoration: none;
	font-size: 15px;
	line-height: 1.6;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
	width: 100%;
}

.file-link:hover {
	text-decoration: underline;
	color: #7c0a10;
}

.file-size {
	font-size: 12px;
	color: #999;
}

/* 最新动态区：优化后融入整体 */
.latest-activities-section {
	margin-bottom: 48px;
	background-color: #faf6f6;
	border-radius: 8px;
	padding: 24px;
}

.latest-activities-list {
	list-style: none;
	margin: 0;
	padding: 0;
}

.latest-activity-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 12px 0;
	border-bottom: 1px dashed #9a0e14;
	transition: background-color 0.3s;
}

.latest-activity-item:hover {
	background-color: #f5f5f5;
	padding-left: 8px;
	border-radius: 4px;
}

.latest-activity-item:last-child {
	border-bottom: none;
}

.activity-link {
	color: #9a0e14;
	text-decoration: none;
	font-size: 16px;
	transition: all 0.3s;
}

.activity-link:hover {
	color: #9a0e14;
	text-decoration: underline;
	text-underline-offset: 4px;
}

.activity-time {
	font-size: 14px;
	color: #999;
}

/* 分隔线：统一样式 */
.section-divider {
	height: 1px;
	background-color: #f0f0f0;
	margin: 32px 0;
}

/* 互动区：布局统一 */
.interaction-area {
	display: flex;
	flex-direction: column;
	gap: 32px;
}

.share-wrap {
	align-self: flex-end;
}

/* 返回顶部按钮：与文章页一致 */
.back-to-top {
	position: fixed;
	bottom: 40px;
	right: 40px;
	width: 48px;
	height: 48px;
	border-radius: 50%;
	background-color: #00A185;
	color: white;
	border: none;
	font-size: 20px;
	cursor: pointer;
	box-shadow: 0 4px 12px rgba(154, 14, 20, 0.3);
	transition: all 0.3s;
	z-index: 100;
}

.back-to-top:hover {
	background-color: #7c0a10;
	transform: translateY(-2px);
}

/* 图片预览模态框：与文章页一致 */
.image-preview {
	position: fixed;
	top: 0;
	left: 0;
	width: 100vw;
	height: 100vh;
	background-color: rgba(0, 0, 0, 0.9);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1000;
	cursor: zoom-out;
}

.preview-img {
	max-width: 90%;
	max-height: 90%;
	object-fit: contain;
	border-radius: 8px;
}

/* 响应式适配：与文章页保持一致的比例 */
@media (max-width: 768px) {
	.activity-detail-container {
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

	.meta-wrap {
		gap: 8px 16px;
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

	.file-section {
		margin-bottom: 32px;
	}

	.file-list {
		grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
		gap: 16px;
	}

	.latest-activities-section {
		margin-bottom: 32px;
		padding: 16px;
	}

	.section-title {
		font-size: 18px;
	}

	.back-to-top {
		width: 40px;
		height: 40px;
		font-size: 18px;
		bottom: 24px;
		right: 24px;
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

	.meta-item {
		width: 100%;
	}

	.latest-activity-item {
		flex-direction: column;
		align-items: flex-start;
		gap: 4px;
	}

	.activity-time {
		font-size: 12px;
	}
}

.time-wrap {
	text-align: left !important;
	font-weight: 500;
	color: #4a5568;
}
</style>