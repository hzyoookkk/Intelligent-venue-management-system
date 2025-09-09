<template>
  <div class="admin-benefit-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会员权益管理</span>
          <div>
            <el-button @click="showCreateDialog" type="primary">新增权益</el-button>
            <el-button @click="refreshBenefits" type="success">刷新</el-button>
          </div>
        </div>
      </template>
      
      <!-- 权益列表 -->
      <el-table :data="benefitList" v-loading="loading" stripe>
        <el-table-column prop="benefitId" label="权益ID" width="80"></el-table-column>
        <el-table-column prop="benefitName" label="权益名称" width="150"></el-table-column>
        <el-table-column prop="description" label="权益描述" min-width="200"></el-table-column>
        <el-table-column prop="benefitType" label="权益类型" width="120">
          <template #default="scope">
            <el-tag :type="getBenefitTypeColor(scope.row.benefitType)">{{ scope.row.benefitType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="benefitValue" label="权益值" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === '启用' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button @click="editBenefit(scope.row)" type="primary" size="small">编辑</el-button>
            <el-button 
              @click="toggleBenefitStatus(scope.row)" 
              :type="scope.row.status === '启用' ? 'warning' : 'success'" 
              size="small"
            >
              {{ scope.row.status === '启用' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 新增/编辑权益对话框 -->
    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="600px"
      @close="resetForm"
    >
      <el-form :model="benefitForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="权益名称" prop="benefitName">
          <el-input v-model="benefitForm.benefitName" placeholder="请输入权益名称"></el-input>
        </el-form-item>
        <el-form-item label="权益描述" prop="description">
          <el-input 
            v-model="benefitForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入权益描述"
          ></el-input>
        </el-form-item>
        <el-form-item label="权益类型" prop="benefitType">
          <el-select v-model="benefitForm.benefitType" placeholder="请选择权益类型">
            <el-option label="折扣" value="折扣"></el-option>
            <el-option label="积分倍率" value="积分倍率"></el-option>
            <el-option label="专属服务" value="专属服务"></el-option>
            <el-option label="优先权" value="优先权"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="权益值" prop="benefitValue">
          <el-input v-model="benefitForm.benefitValue" placeholder="请输入权益值"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="benefitForm.status" placeholder="请选择状态">
            <el-option label="启用" value="启用"></el-option>
            <el-option label="禁用" value="禁用"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveBenefit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const benefitList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增权益')
const formRef = ref()
const isEdit = ref(false)

const benefitForm = reactive({
  benefitId: null,
  benefitName: '',
  description: '',
  benefitType: '',
  benefitValue: '',
  status: '启用'
})

const formRules = {
  benefitName: [
    { required: true, message: '请输入权益名称', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入权益描述', trigger: 'blur' }
  ],
  benefitType: [
    { required: true, message: '请选择权益类型', trigger: 'change' }
  ],
  benefitValue: [
    { required: true, message: '请输入权益值', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const loadBenefitList = () => {
  loading.value = true
  get('/api/member-benefits', {}, (data) => {
    benefitList.value = data
    loading.value = false
  }, (message) => {
    ElMessage.error('获取权益列表失败：' + message)
    loading.value = false
  })
}

const showCreateDialog = () => {
  dialogTitle.value = '新增权益'
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const editBenefit = (benefit) => {
  dialogTitle.value = '编辑权益'
  isEdit.value = true
  Object.assign(benefitForm, benefit)
  dialogVisible.value = true
}

const saveBenefit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      if (isEdit.value) {
        updateBenefit()
      } else {
        createBenefit()
      }
    }
  })
}

const createBenefit = () => {
  post('/api/member-benefits', benefitForm, (message) => {
    ElMessage.success('权益创建成功')
    dialogVisible.value = false
    loadBenefitList()
  }, (message) => {
    ElMessage.error('创建失败：' + message)
  })
}

const updateBenefit = () => {
  put(`/api/member-benefits/${benefitForm.benefitId}`, benefitForm, (message) => {
    ElMessage.success('权益更新成功')
    dialogVisible.value = false
    loadBenefitList()
  }, (message) => {
    ElMessage.error('更新失败：' + message)
  })
}

const toggleBenefitStatus = (benefit) => {
  const newStatus = benefit.status === '启用' ? '禁用' : '启用'
  const action = newStatus === '启用' ? '启用' : '禁用'
  
  ElMessageBox.confirm(
    `确定要${action}权益"${benefit.benefitName}"吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    put(`/api/member-benefits/${benefit.benefitId}/status?status=${newStatus}`, {}, (message) => {
      ElMessage.success(`权益${action}成功`)
      loadBenefitList()
    }, (message) => {
      ElMessage.error(`${action}失败：` + message)
    })
  })
}

const refreshBenefits = () => {
  loadBenefitList()
}

const resetForm = () => {
  Object.assign(benefitForm, {
    benefitId: null,
    benefitName: '',
    description: '',
    benefitType: '',
    benefitValue: '',
    status: '启用'
  })
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const getBenefitTypeColor = (type) => {
  switch (type) {
    case '折扣': return 'success'
    case '积分倍率': return 'primary'
    case '专属服务': return 'warning'
    case '优先权': return 'danger'
    default: return 'info'
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadBenefitList()
})
</script>

<style scoped>
.admin-benefit-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  text-align: right;
}

.el-table {
  margin-top: 20px;
}
</style>