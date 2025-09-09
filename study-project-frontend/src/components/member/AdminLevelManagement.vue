<template>
  <div class="admin-level-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会员等级管理</span>
          <div>
            <el-button @click="showCreateDialog" type="primary">新增等级</el-button>
            <el-button @click="refreshLevels" type="success">刷新</el-button>
          </div>
        </div>
      </template>
      
      <!-- 等级统计 -->
      <div class="stats-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.totalLevels || 0 }}</div>
                <div class="stat-label">总等级数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.enabledLevels || 0 }}</div>
                <div class="stat-label">启用等级</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.totalMembers || 0 }}</div>
                <div class="stat-label">会员总数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.upgradesThisMonth || 0 }}</div>
                <div class="stat-label">本月升级</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 等级列表 -->
      <el-table :data="levelList" v-loading="loading" stripe>
        <el-table-column prop="levelId" label="ID" width="80"></el-table-column>
        <el-table-column prop="levelName" label="等级名称" width="120">
          <template #default="scope">
            <el-tag :type="getLevelColor(scope.row.levelName)">{{ scope.row.levelName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
        <el-table-column prop="requiredPoints" label="所需积分" width="120"></el-table-column>
        <el-table-column prop="discountRate" label="折扣比例" width="120">
          <template #default="scope">
            {{ (scope.row.discountRate * 100).toFixed(1) }}%
          </template>
        </el-table-column>
        <el-table-column prop="pointsMultiplier" label="积分倍率" width="120">
          <template #default="scope">
            {{ scope.row.pointsMultiplier }}倍
          </template>
        </el-table-column>
        <el-table-column prop="isEnabled" label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.isEnabled"
              @change="updateLevelStatus(scope.row)"
              active-text="启用"
              inactive-text="禁用"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button @click="editLevel(scope.row)" type="primary" size="small">编辑</el-button>
            <el-button @click="viewLevelMembers(scope.row)" type="info" size="small">查看会员</el-button>
            <el-button @click="deleteLevel(scope.row)" type="danger" size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 创建/编辑等级对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑等级' : '新增等级'"
      width="600px"
      @close="resetForm"
    >
      <el-form :model="levelForm" :rules="levelRules" ref="levelFormRef" label-width="120px">
        <el-form-item label="等级名称" prop="levelName">
          <el-input v-model="levelForm.levelName" placeholder="请输入等级名称"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="levelForm.description" type="textarea" rows="3" placeholder="请输入等级描述"></el-input>
        </el-form-item>
        <el-form-item label="所需积分" prop="requiredPoints">
          <el-input-number v-model="levelForm.requiredPoints" :min="0" :step="100" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="折扣比例" prop="discountRate">
          <el-input-number v-model="levelForm.discountRate" :min="0" :max="1" :step="0.01" :precision="2" style="width: 100%">
            <template #append>%</template>
          </el-input-number>
          <div class="form-tip">输入0-1之间的小数，如0.9表示9折</div>
        </el-form-item>
        <el-form-item label="积分倍率" prop="pointsMultiplier">
          <el-input-number v-model="levelForm.pointsMultiplier" :min="1" :step="0.1" :precision="1" style="width: 100%">
            <template #append>倍</template>
          </el-input-number>
        </el-form-item>
        <el-form-item label="特殊权益" prop="specialBenefits">
          <el-input v-model="levelForm.specialBenefits" type="textarea" rows="2" placeholder="请输入特殊权益描述"></el-input>
        </el-form-item>
        <el-form-item label="是否启用" prop="isEnabled">
          <el-switch v-model="levelForm.isEnabled" active-text="启用" inactive-text="禁用"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveLevelForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 等级会员列表对话框 -->
    <el-dialog
      v-model="membersDialogVisible"
      :title="`${selectedLevel?.levelName} 等级会员列表`"
      width="800px"
    >
      <el-table :data="levelMembers" v-loading="membersLoading" stripe>
        <el-table-column prop="memberId" label="会员ID" width="100"></el-table-column>
        <el-table-column prop="username" label="用户名" width="150"></el-table-column>
        <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
        <el-table-column prop="points" label="积分" width="100"></el-table-column>
        <el-table-column prop="joinTime" label="加入时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.joinTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const membersLoading = ref(false)
const dialogVisible = ref(false)
const membersDialogVisible = ref(false)
const isEdit = ref(false)
const levelList = ref([])
const statistics = ref({})
const levelMembers = ref([])
const selectedLevel = ref(null)
const levelFormRef = ref()

const levelForm = reactive({
  levelId: null,
  levelName: '',
  description: '',
  requiredPoints: 0,
  discountRate: 1.0,
  pointsMultiplier: 1.0,
  specialBenefits: '',
  isEnabled: true
})

const levelRules = {
  levelName: [
    { required: true, message: '请输入等级名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入等级描述', trigger: 'blur' }
  ],
  requiredPoints: [
    { required: true, message: '请输入所需积分', trigger: 'blur' },
    { type: 'number', min: 0, message: '积分不能小于0', trigger: 'blur' }
  ],
  discountRate: [
    { required: true, message: '请输入折扣比例', trigger: 'blur' },
    { type: 'number', min: 0, max: 1, message: '折扣比例应在0-1之间', trigger: 'blur' }
  ],
  pointsMultiplier: [
    { required: true, message: '请输入积分倍率', trigger: 'blur' },
    { type: 'number', min: 1, message: '积分倍率不能小于1', trigger: 'blur' }
  ]
}

// 加载等级列表
const loadLevels = () => {
  loading.value = true
  get('/api/member-levels', {}, (data) => {
    levelList.value = Array.isArray(data) ? data : []
    loading.value = false
  }, (message) => {
    ElMessage.error('获取等级列表失败: ' + message)
    loading.value = false
  })
}

// 加载统计信息
const loadStatistics = () => {
  get('/api/member-levels/statistics', {}, (data) => {
    statistics.value = data
  }, (message) => {
    console.log('获取统计信息失败:', message)
  })
}

// 刷新数据
const refreshLevels = () => {
  loadLevels()
  loadStatistics()
}

// 显示创建对话框
const showCreateDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

// 编辑等级
const editLevel = (level) => {
  isEdit.value = true
  Object.assign(levelForm, level)
  dialogVisible.value = true
}

// 保存等级表单
const saveLevelForm = () => {
  levelFormRef.value.validate((valid) => {
    if (valid) {
      const url = isEdit.value ? `/api/member-levels/${levelForm.levelId}` : '/api/member-levels'
      const method = isEdit.value ? put : post
      
      method(url, levelForm, (data) => {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        loadLevels()
      }, (message) => {
        ElMessage.error(isEdit.value ? '更新失败: ' + message : '创建失败: ' + message)
      })
    }
  })
}

// 更新等级状态
const updateLevelStatus = (level) => {
  const status = level.isEnabled ? 'active' : 'inactive'
  const formData = new FormData()
  formData.append('status', status)
  
  put(`/api/member-levels/${level.levelId}/status`, formData, (data) => {
    ElMessage.success('状态更新成功')
  }, (message) => {
    ElMessage.error('状态更新失败: ' + message)
    // 恢复原状态
    level.isEnabled = !level.isEnabled
  })
}

// 删除等级
const deleteLevel = (level) => {
  ElMessageBox.confirm(
    `确定要删除等级 "${level.levelName}" 吗？此操作不可恢复。`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 这里应该调用删除API，但后端可能没有实现
    ElMessage.info('删除功能暂未实现')
  })
}

// 查看等级会员
const viewLevelMembers = (level) => {
  selectedLevel.value = level
  membersLoading.value = true
  membersDialogVisible.value = true
  
  // 这里应该调用获取等级会员的API
  // 暂时使用模拟数据
  setTimeout(() => {
    levelMembers.value = [
      {
        memberId: 1,
        username: 'user1',
        email: 'user1@example.com',
        points: level.requiredPoints + 100,
        joinTime: new Date().toISOString()
      }
    ]
    membersLoading.value = false
  }, 1000)
}

// 重置表单
const resetForm = () => {
  Object.assign(levelForm, {
    levelId: null,
    levelName: '',
    description: '',
    requiredPoints: 0,
    discountRate: 1.0,
    pointsMultiplier: 1.0,
    specialBenefits: '',
    isEnabled: true
  })
  if (levelFormRef.value) {
    levelFormRef.value.clearValidate()
  }
}

// 获取等级颜色
const getLevelColor = (levelName) => {
  const colorMap = {
    '青铜': 'warning',
    '白银': 'info',
    '黄金': 'warning',
    '铂金': 'success',
    '钻石': 'primary',
    '王者': 'danger'
  }
  return colorMap[levelName] || 'info'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadLevels()
  loadStatistics()
})
</script>

<style scoped>
.admin-level-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-section {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-content {
  padding: 10px;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.dialog-footer {
  text-align: right;
}
</style>