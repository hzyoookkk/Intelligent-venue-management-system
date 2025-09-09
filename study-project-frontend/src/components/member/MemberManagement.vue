<template>
  <div class="member-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会员管理</span>
          <el-button @click="refreshList" type="primary" size="small">刷新</el-button>
        </div>
      </template>
      
      <!-- 搜索筛选 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="会员等级">
            <el-select v-model="filterForm.level" placeholder="选择会员等级" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="青铜会员" value="青铜会员"></el-option>
              <el-option label="白银会员" value="白银会员"></el-option>
              <el-option label="黄金会员" value="黄金会员"></el-option>
              <el-option label="铂金会员" value="铂金会员"></el-option>
              <el-option label="钻石会员" value="钻石会员"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="filterMembers" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 会员列表 -->
      <el-table :data="memberList" v-loading="loading" stripe>
        <el-table-column prop="memberId" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="120"></el-table-column>
        <el-table-column prop="email" label="邮箱" width="200"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="130"></el-table-column>
        <el-table-column prop="level" label="会员等级" width="100">
          <template #default="scope">
            <el-tag :type="getLevelType(scope.row.level)">{{ scope.row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="80"></el-table-column>
        <el-table-column prop="registerTime" label="注册时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.registerTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button @click="editMember(scope.row)" type="primary" size="small">编辑</el-button>
            <el-button @click="updatePoints(scope.row)" type="warning" size="small">积分管理</el-button>
            <el-button @click="checkLevelUpgrade(scope.row)" type="success" size="small">检查升级</el-button>
            <el-button @click="viewPointsHistory(scope.row)" type="info" size="small">积分记录</el-button>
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
    
    <!-- 编辑会员对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑会员信息" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="会员等级" prop="level">
          <el-select v-model="editForm.level" placeholder="选择会员等级">
            <el-option label="青铜会员" value="青铜会员"></el-option>
            <el-option label="白银会员" value="白银会员"></el-option>
            <el-option label="黄金会员" value="黄金会员"></el-option>
            <el-option label="铂金会员" value="铂金会员"></el-option>
            <el-option label="钻石会员" value="钻石会员"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button @click="saveMemberEdit" type="primary" :loading="editLoading">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 积分管理对话框 -->
    <el-dialog v-model="pointsDialogVisible" title="积分管理" width="400px">
      <el-form :model="pointsForm" :rules="pointsRules" ref="pointsFormRef" label-width="100px">
        <el-form-item label="当前积分">
          <el-input v-model="pointsForm.currentPoints" disabled></el-input>
        </el-form-item>
        <el-form-item label="新积分" prop="newPoints">
          <el-input-number v-model="pointsForm.newPoints" :min="0" :max="999999" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsDialogVisible = false">取消</el-button>
        <el-button @click="savePointsUpdate" type="primary" :loading="pointsLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const editLoading = ref(false)
const pointsLoading = ref(false)
const editDialogVisible = ref(false)
const pointsDialogVisible = ref(false)
const editFormRef = ref()
const pointsFormRef = ref()

const memberList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filterForm = reactive({
  level: ''
})

const editForm = reactive({
  memberId: null,
  username: '',
  email: '',
  phone: '',
  level: ''
})

const pointsForm = reactive({
  memberId: null,
  username: '',
  currentPoints: 0,
  newPoints: 0
})

const editRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  level: [
    { required: true, message: '请选择会员等级', trigger: 'change' }
  ]
}

const pointsRules = {
  newPoints: [
    { required: true, message: '请输入新积分', trigger: 'blur' },
    { type: 'number', min: 0, message: '积分不能为负数', trigger: 'blur' }
  ]
}

const loadMemberList = () => {
  loading.value = true
  const url = filterForm.level ? `/api/members/level/${filterForm.level}` : '/api/members/list'
  
  get(url, (data) => {
    memberList.value = Array.isArray(data) ? data : []
    total.value = memberList.value.length
    loading.value = false
  }, (message) => {
    ElMessage.error('获取会员列表失败: ' + message)
    loading.value = false
  })
}

const refreshList = () => {
  loadMemberList()
}

const filterMembers = () => {
  currentPage.value = 1
  loadMemberList()
}

const resetFilter = () => {
  filterForm.level = ''
  currentPage.value = 1
  loadMemberList()
}

const editMember = (member) => {
  Object.assign(editForm, {
    memberId: member.memberId,
    username: member.username,
    email: member.email,
    phone: member.phone,
    level: member.level
  })
  editDialogVisible.value = true
}

const saveMemberEdit = () => {
  editFormRef.value.validate((valid) => {
    if (valid) {
      editLoading.value = true
      
      // 更新会员等级
      const levelData = {
        memberId: editForm.memberId,
        level: editForm.level
      }
      
      const formData = new FormData()
      formData.append('level', editForm.level)
      
      put(`/api/members/${editForm.memberId}/level`, formData, (message) => {
        ElMessage.success('会员等级更新成功')
        
        // 更新会员信息
        const profileData = {
          email: editForm.email,
          phone: editForm.phone
        }
        
        put('/api/members/profile', profileData, (message) => {
          ElMessage.success('会员信息更新成功')
          editDialogVisible.value = false
          editLoading.value = false
          loadMemberList()
        }, (message) => {
          ElMessage.error(message)
          editLoading.value = false
        })
      }, (message) => {
        ElMessage.error(message)
        editLoading.value = false
      })
    }
  })
}

const updatePoints = (member) => {
  Object.assign(pointsForm, {
    memberId: member.memberId,
    username: member.username,
    currentPoints: member.points,
    newPoints: member.points
  })
  pointsDialogVisible.value = true
}

const savePointsUpdate = () => {
  pointsFormRef.value.validate((valid) => {
    if (valid) {
      pointsLoading.value = true
      const pointsChange = pointsForm.newPoints - pointsForm.currentPoints
      
      if (pointsChange > 0) {
        // 增加积分
        const pointsData = {
          memberId: pointsForm.memberId,
          points: pointsChange,
          description: '管理员手动增加积分'
        }
        
        post(`/api/members/${pointsForm.memberId}/points/add`, pointsData, (message) => {
          ElMessage.success('积分增加成功')
          pointsDialogVisible.value = false
          pointsLoading.value = false
          loadMemberList()
        }, (message) => {
          ElMessage.error('积分增加失败: ' + message)
          pointsLoading.value = false
        })
      } else if (pointsChange < 0) {
        // 扣除积分
        const pointsData = {
          memberId: pointsForm.memberId,
          points: Math.abs(pointsChange),
          description: '管理员手动扣除积分'
        }
        
        post(`/api/members/${pointsForm.memberId}/points/deduct`, pointsData, (message) => {
          ElMessage.success('积分扣除成功')
          pointsDialogVisible.value = false
          pointsLoading.value = false
          loadMemberList()
        }, (message) => {
          ElMessage.error('积分扣除失败: ' + message)
          pointsLoading.value = false
        })
      } else {
        ElMessage.info('积分无变化')
        pointsDialogVisible.value = false
        pointsLoading.value = false
      }
    }
  })
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadMemberList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadMemberList()
}

const getLevelType = (level) => {
  switch (level) {
    case '钻石会员': return 'danger'
    case '铂金会员': return 'warning'
    case '黄金会员': return 'success'
    case '白银会员': return 'info'
    case '青铜会员': return ''
    default: return 'info'
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

// 检查会员等级升级
const checkLevelUpgrade = (member) => {
  ElMessageBox.confirm(
    `确定要检查会员 "${member.username}" 的等级升级吗？`,
    '确认检查',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    post(`/api/member-levels/check-upgrade/${member.memberId}`, {}, (data) => {
      if (data.upgraded) {
        ElMessage.success(`会员等级已升级到: ${data.newLevel}`)
      } else {
        ElMessage.info('当前积分不足以升级')
      }
      loadMemberList()
    }, (message) => {
      ElMessage.error('检查升级失败: ' + message)
    })
  })
}

// 查看积分记录
const viewPointsHistory = (member) => {
  // 这里可以打开一个新的对话框显示积分记录，或者跳转到积分记录页面
  ElMessage.info(`查看会员 "${member.username}" 的积分记录功能待实现`)
}

onMounted(() => {
  loadMemberList()
})
</script>

<style scoped>
.member-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>