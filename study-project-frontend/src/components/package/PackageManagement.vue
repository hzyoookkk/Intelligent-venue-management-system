<template>
  <div class="package-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>套餐管理</span>
          <div>
            <el-button @click="showCreateDialog" type="primary">新增套餐</el-button>
            <el-button @click="refreshPackages" type="success">刷新</el-button>
          </div>
        </div>
      </template>
      
      <!-- 套餐列表 -->
      <el-table :data="packageList" v-loading="loading" stripe>
        <el-table-column prop="packageId" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="套餐名称" width="150"></el-table-column>
        <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="100">
          <template #default="scope">
            {{ scope.row.duration }}小时
          </template>
        </el-table-column>
        <el-table-column prop="minMemberLevel" label="适用等级" width="120"></el-table-column>
        <el-table-column prop="validityPeriod" label="有效期" width="100">
          <template #default="scope">
            {{ scope.row.validityPeriod }}天
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusColor(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button @click="editPackage(scope.row)" type="primary" size="small">编辑</el-button>
            <el-button @click="toggleStatus(scope.row)" :type="scope.row.status === '启用' ? 'warning' : 'success'" size="small">
              {{ scope.row.status === '启用' ? '禁用' : '启用' }}
            </el-button>
            <el-button @click="deletePackage(scope.row)" type="danger" size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 创建/编辑套餐对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="60%">
      <el-form :model="packageForm" :rules="packageRules" ref="packageFormRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="套餐名称" prop="name">
              <el-input v-model="packageForm.name" placeholder="请输入套餐名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="packageForm.price" :min="0" :precision="2" placeholder="请输入价格"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="时长(小时)" prop="duration">
              <el-input-number v-model="packageForm.duration" :min="1" placeholder="请输入时长"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="有效期(天)" prop="validityPeriod">
              <el-input-number v-model="packageForm.validityPeriod" :min="1" placeholder="请输入有效期"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="适用等级" prop="minMemberLevel">
              <el-select v-model="packageForm.minMemberLevel" placeholder="请选择适用等级">
                <el-option label="青铜会员" value="青铜会员"></el-option>
                <el-option label="白银会员" value="白银会员"></el-option>
                <el-option label="黄金会员" value="黄金会员"></el-option>
                <el-option label="铂金会员" value="铂金会员"></el-option>
                <el-option label="钻石会员" value="钻石会员"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="packageForm.status" placeholder="请选择状态">
                <el-option label="启用" value="启用"></el-option>
                <el-option label="禁用" value="禁用"></el-option>
                <el-option label="草稿" value="草稿"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input v-model="packageForm.description" type="textarea" :rows="3" placeholder="请输入套餐描述"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="savePackage" :loading="saving">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put, del } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const packageList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const packageForm = reactive({
  packageId: null,
  name: '',
  description: '',
  price: 0,
  duration: 1,
  minMemberLevel: '',
  validityPeriod: 30,
  status: '启用'
})

const packageRules = {
  name: [
    { required: true, message: '请输入套餐名称', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请输入时长', trigger: 'blur' }
  ],
  minMemberLevel: [
    { required: true, message: '请选择适用等级', trigger: 'change' }
  ],
  validityPeriod: [
    { required: true, message: '请输入有效期', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入套餐描述', trigger: 'blur' }
  ]
}

// 加载套餐列表
const loadPackages = () => {
  loading.value = true
  
  get('/api/packages', {},
    (data) => {
      packageList.value = data || []
      total.value = packageList.value.length
      loading.value = false
    },
    (error) => {
      ElMessage.error('加载套餐列表失败：' + error)
      loading.value = false
    }
  )
}

// 刷新套餐列表
const refreshPackages = () => {
  loadPackages()
}

// 显示创建对话框
const showCreateDialog = () => {
  resetForm()
  dialogTitle.value = '新增套餐'
  isEdit.value = false
  dialogVisible.value = true
}

// 编辑套餐
const editPackage = (pkg) => {
  Object.assign(packageForm, pkg)
  dialogTitle.value = '编辑套餐'
  isEdit.value = true
  dialogVisible.value = true
}

// 保存套餐
const savePackage = () => {
  const formRef = document.querySelector('.el-form')
  if (!formRef) return
  
  // 简单验证
  if (!packageForm.name || !packageForm.description || !packageForm.minMemberLevel) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  saving.value = true
  
  const packageData = { ...packageForm }
  delete packageData.packageId // 创建时不需要ID
  
  if (isEdit.value) {
    // 更新套餐
    put(`/api/packages/${packageForm.packageId}`, packageData,
      (data) => {
        ElMessage.success('套餐更新成功')
        dialogVisible.value = false
        saving.value = false
        loadPackages()
      },
      (error) => {
        ElMessage.error('更新失败：' + error)
        saving.value = false
      }
    )
  } else {
    // 创建套餐
    post('/api/packages', packageData,
      (data) => {
        ElMessage.success('套餐创建成功')
        dialogVisible.value = false
        saving.value = false
        loadPackages()
      },
      (error) => {
        ElMessage.error('创建失败：' + error)
        saving.value = false
      }
    )
  }
}

// 切换状态
const toggleStatus = (pkg) => {
  const newStatus = pkg.status === '启用' ? '禁用' : '启用'
  
  ElMessageBox.confirm(
    `确定要${newStatus}套餐"${pkg.name}"吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const updateData = { ...pkg, status: newStatus }
    
    put(`/api/packages/${pkg.packageId}`, updateData,
      (data) => {
        ElMessage.success(`套餐已${newStatus}`)
        loadPackages()
      },
      (error) => {
        ElMessage.error('操作失败：' + error)
      }
    )
  })
}

// 删除套餐
const deletePackage = (pkg) => {
  ElMessageBox.confirm(
    `确定要删除套餐"${pkg.name}"吗？此操作不可恢复！`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    del(`/api/packages/${pkg.packageId}`,
      (data) => {
        ElMessage.success('套餐删除成功')
        loadPackages()
      },
      (error) => {
        ElMessage.error('删除失败：' + error)
      }
    )
  })
}

// 重置表单
const resetForm = () => {
  packageForm.packageId = null
  packageForm.name = ''
  packageForm.description = ''
  packageForm.price = 0
  packageForm.duration = 1
  packageForm.minMemberLevel = ''
  packageForm.validityPeriod = 30
  packageForm.status = '启用'
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    '启用': 'success',
    '禁用': 'danger',
    '草稿': 'warning'
  }
  return colorMap[status] || 'info'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadPackages()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadPackages()
}

onMounted(() => {
  loadPackages()
})
</script>

<style scoped>
.package-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.dialog-footer {
  text-align: right;
}
</style>