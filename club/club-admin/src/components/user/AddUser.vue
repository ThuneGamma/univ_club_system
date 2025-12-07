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
				<el-option label="保密" :value="2"></el-option>  
			</el-select>  
		</el-form-item>  
		  
		<el-form-item label="学院" prop="institute">  
			<el-input v-model="user.institute" placeholder="请输入所在学院"></el-input>  
		</el-form-item>  
		  
		  
		<el-form-item label="密码" prop="password">  
			<el-input v-model="user.password" type="password" placeholder="请输入密码（6-16位）"></el-input>  
		</el-form-item>  
		  
		<!-- <el-form-item label="用户类型" prop="userTypeId">  
			<el-select v-model="user.userTypeId" placeholder="请选择用户类型">  
				<el-option v-for="userType in userTypeList" :key="userType.id" :label="userType.type" :value="userType.id"></el-option>  
			</el-select>  
		</el-form-item>   -->
		  
		<el-form-item>  
			<el-button type="primary" @click="add">添加</el-button>  
			<el-button @click="goBack">返回</el-button> <!-- 统一按钮文本为"返回"，与第一个界面一致 -->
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
			userTypeList: [],  
			userRules: {  
				account: [  
					{ required: true, message: '请输入账号', trigger: 'blur' },  
					{ min: 1, max: 20, message: '账号长度在 1 到 20 个字符', trigger: 'blur' }  
				],  
				name: [  
					{ required: true, message: "请输入真实姓名", trigger: "blur" }  
				],  
				sex: [  
					{ required: true, message: '请选择性别', trigger: 'change' }  
				],  
				institute: [  
					{ required: true, message: '请输入学院', trigger: 'blur' }  
				],  
				password: [  
					{ required: true, message: '请输入密码', trigger: 'blur' },  
					{ min: 6, max: 16, message: '密码长度在 6 到 16 个字符', trigger: 'blur' }  
				],  
				userTypeId: [  
					{ required: true, message: '请选择用户类型', trigger: 'change' }  
				]  
			}  
		};  
	},  
	methods: {  
		add: function() {  
			this.$refs.userFormRef.validate((valid) => {  
				if (valid) {  
					this.$axios.post('/api/users/', this.user).then(res => {  
						if (res.data.code == OK) {  
							this.$message({  
								message: '添加用户成功',  
								type: 'success'  
							});  
							this.resetForm(); // 保留添加成功后的重置逻辑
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
		resetForm() {  
			this.$refs.userFormRef.resetFields();  
		},  
		// 统一返回方法，与第一个界面功能一致
		goBack() {  
			this.$router.back(); // 返回上一页
		},  
		getuserTypeList: function() {  
			this.$axios.get('/api/userTypes').then(res => {  
				if (res.data.code == OK) {  
					this.userTypeList = res.data.data;  
				} else {  
					this.$message.error(res.data.data);  
				}  
			});  
		}  
	},  
	created() {  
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
/* 保持与第一个界面一致的style结构，移除额外自定义样式 */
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
</style>