<template>  
	<el-form class="" :model="user" :rules="userRules" ref="userFormRef" label-width="100px">  
		<el-form-item label="账号/昵称" prop="account">  
			<el-input v-model="user.account" placeholder="请输入登录账号/昵称"></el-input>  
		</el-form-item>  
		<el-form-item label="用户名" prop="name">  
			<el-input v-model="user.name" placeholder="请输入真实姓名"></el-input>  
		</el-form-item>  
		  
		<el-form-item label="用户性别" prop="sex">  
			<el-select v-model="user.sex" placeholder="请选择性别">  
				<el-option label="男" :value="0"></el-option>  
				<el-option label="女" :value="1"></el-option>  
				<!-- <el-option label="保密" :value="2"></el-option>   -->
			</el-select>  
		</el-form-item>  
		  
		<el-form-item label="学院" prop="institute">  
			<el-input v-model="user.institute" placeholder="请输入所在学院"></el-input>  
		</el-form-item>  
		  
		<el-form-item label="密码" prop="password">  
			<el-input v-model="user.password" type="password" placeholder="留空则不修改密码"></el-input>  
		</el-form-item>  
		  
		<!-- <el-form-item label="用户类型" prop="userTypeId">  
			<el-select v-model="user.userTypeId" placeholder="请选择用户类型">  
				<el-option v-for="userType in userTypeList" :key="userType.id" :label="userType.type" :value="userType.id"></el-option>  
			</el-select>  
		</el-form-item>   -->
		  
		<el-form-item>  
			<el-button type="primary" @click="update">更新</el-button>  
			<el-button @click="goBack">返回</el-button>  
		</el-form-item>  
	</el-form>  
</template>  
  
<script>  
const OK = 200;  
export default {  
	data() {  
		return {  
			user: {  
				name: '',  
				sex: null,  
				institute: '',  
				account: '',  
				password: '',  
				userTypeId: null  
			},  
			originalUser: {}, // 保存原始用户数据  
			userTypeList: [],  
			userRules: {  
				name: [  
					{ required: true, message: '请输入用户名称', trigger: 'blur' }  
				],  
				sex: [  
					{ required: true, message: '请选择性别', trigger: 'change' }  
				],  
				institute: [  
					{ required: true, message: '请输入学院', trigger: 'blur' }  
				],  
				account: [  
					{ required: true, message: '请输入账号', trigger: 'blur' },  
					{ min: 1, max: 20, message: '账号长度在 1 到 20 个字符', trigger: 'blur' }  
				],  
				password: [  
					{ min: 6, max: 16, message: '密码长度在 6 到 16 个字符', trigger: 'blur' }  
				],  
				userTypeId: [  
					{ required: true, message: '请选择用户类型', trigger: 'change' }  
				]  
			}  
		};  
	},  
	methods: {  
		get: function(id) {  
			console.log(this.user);  
			this.$axios.get('/api/users/' + id).then(res => {  
				console.log(this.user);  
				console.log(res.data);  
				if (res.data.code == OK) {  
					this.user = res.data.data;  
					// 保存原始数据，用于更新时恢复密码  
					this.originalUser = {...res.data.data};  
					// 编辑时密码字段置空，避免显示明文  
					this.user.password = '';  
				} else {  
					this.$message({  
						message: res.data.message,  
						type: 'error'  
					});  
				}  
			});  
		},  
		update: function() {  
			this.$refs.userFormRef.validate((valid) => {  
				if (valid) {  
					// 如果密码为空，使用原密码  
					const updateData = {  
						...this.user,  
						password: this.user.password || this.originalUser.password  
					};  
					  
					console.log(updateData);  
					this.$axios.put('/api/users/', updateData).then(res => {  
						console.log(res.data);  
						if (res.data.code == OK) {  
							this.$message({  
								message: '更新用户成功',  
								type: 'success'  
							});  
                    		this.$router.push({name: 'UserList'});  
						} else {  
							this.$message({  
								message: res.data.message,  
								type: 'error'  
							});  
						}  
					});  
				}  
			});  
		},  
		getuserTypeList: function() {  
			this.$axios.get('/api/userTypes').then(res => {  
				if (res.data.code == OK) {  
					this.userTypeList = res.data.data;  
				} else {  
					this.$message.error(res.data.data);  
				}  
			});  
		},  
		goBack:function(){  
			this.$router.back(-1)  
		}  
	},  
	created() {  
		var id = this.$route.query.id;  
		this.get(id);  
		this.getuserTypeList();  
	},  
	watch: {  
		$route(to, from) {  
			this.getuserTypeList();  
		}  
	}  
};  
</script>
  
<style scoped="scoped">  
/* 保持与所有界面一致的样式结构 */  
.title {  
	display: block;  
	font-size: 24px;  
	color: #9a0e14;  
	margin-top: 10px;  
}  
.content {  
	line-height: 150%;  
	padding: 10px 20px;  
	text-indent: 35px;  
	text-align: left;  
}  
/* 统一按钮间距，与其他界面保持一致 */  
.el-form-item .el-button {  
	margin-right: 10px;  
}  
/* 优化表单项间距，提升视觉协调性 */  
.el-form-item {  
	margin-bottom: 20px;  
}  
</style>