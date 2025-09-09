<template>
  <div class="package-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>套餐列表</span>
          <div>
            <el-button @click="refreshPackages" type="success" size="small">刷新</el-button>
          </div>
        </div>
      </template>
      
      <!-- 筛选区域 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="会员等级">
            <el-select v-model="filterForm.memberLevel" placeholder="选择会员等级" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="青铜会员" value="青铜会员"></el-option>
              <el-option label="白银会员" value="白银会员"></el-option>
              <el-option label="黄金会员" value="黄金会员"></el-option>
              <el-option label="铂金会员" value="铂金会员"></el-option>
              <el-option label="钻石会员" value="钻石会员"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="价格范围">
            <el-input-number v-model="filterForm.minPrice" placeholder="最低价格" :min="0" style="width: 120px;"></el-input-number>
            <span style="margin: 0 10px;">-</span>
            <el-input-number v-model="filterForm.maxPrice" placeholder="最高价格" :min="0" style="width: 120px;"></el-input-number>
          </el-form-item>
          <el-form-item>
            <el-button @click="filterPackages" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 套餐卡片列表 -->
      <div class="package-grid" v-loading="loading">
        <div v-for="pkg in packageList" :key="pkg.packageId" class="package-card">
          <el-card class="package-item" shadow="hover">
            <div class="package-header">
              <h3>{{ pkg.name }}</h3>
              <el-tag :type="getStatusColor(pkg.status)">{{ pkg.status }}</el-tag>
            </div>
            <div class="package-content">
              <p class="package-description">{{ pkg.description }}</p>
              <div class="package-details">
                <div class="detail-item">
                  <span class="label">价格：</span>
                  <span class="price">¥{{ pkg.price }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">时长：</span>
                  <span>{{ pkg.duration }}小时</span>
                </div>
                <div class="detail-item">
                  <span class="label">适用等级：</span>
                  <span>{{ pkg.minMemberLevel }}</span>
                </div>
                <div class="detail-item">
                  <span class="label">有效期：</span>
                  <span>{{ pkg.validityPeriod }}天</span>
                </div>
              </div>
            </div>
            <div class="package-actions">
              <el-button 
                @click="purchasePackage(pkg)" 
                type="primary" 
                size="small"
                :disabled="pkg.status !== 'onSale' && pkg.status !== '启用'"
              >
                购买套餐
              </el-button>
              <el-button @click="viewDetails(pkg)" type="info" size="small">查看详情</el-button>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 购买套餐对话框 -->
    <el-dialog v-model="purchaseDialogVisible" title="购买套餐" width="50%">
      <div v-if="selectedPackage">
        <div class="purchase-info">
          <h4>套餐信息</h4>
          <p><strong>套餐名称：</strong>{{ selectedPackage.name }}</p>
          <p><strong>价格：</strong>¥{{ selectedPackage.price }}</p>
          <p><strong>时长：</strong>{{ selectedPackage.duration }}小时</p>
          <p><strong>有效期：</strong>{{ selectedPackage.validityPeriod }}天</p>
        </div>
        
        <el-form :model="purchaseForm" :rules="purchaseRules" ref="purchaseFormRef" label-width="100px">
          <el-form-item label="支付方式" prop="paymentMethod">
            <el-select v-model="purchaseForm.paymentMethod" placeholder="请选择支付方式">
              <el-option label="微信支付" value="微信支付"></el-option>
              <el-option label="支付宝" value="支付宝"></el-option>
              <el-option label="银行卡" value="银行卡"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="purchaseForm.remark" type="textarea" placeholder="请输入备注信息"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="purchaseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmPurchase" :loading="purchasing">确认购买</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 套餐详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="套餐详情" width="60%">
      <div v-if="selectedPackage">
        <div class="detail-content">
          <h4>{{ selectedPackage.name }}</h4>
          <p><strong>描述：</strong>{{ selectedPackage.description }}</p>
          <p><strong>价格：</strong>¥{{ selectedPackage.price }}</p>
          <p><strong>时长：</strong>{{ selectedPackage.duration }}小时</p>
          <p><strong>适用等级：</strong>{{ selectedPackage.minMemberLevel }}</p>
          <p><strong>有效期：</strong>{{ selectedPackage.validityPeriod }}天</p>
          <p><strong>状态：</strong><el-tag :type="getStatusColor(selectedPackage.status)">{{ selectedPackage.status }}</el-tag></p>
          <p><strong>创建时间：</strong>{{ formatDate(selectedPackage.createTime) }}</p>
          <p><strong>更新时间：</strong>{{ formatDate(selectedPackage.updateTime) }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const packageList = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const purchaseDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const selectedPackage = ref(null)
const purchasing = ref(false)

const filterForm = reactive({
  memberLevel: '',
  minPrice: null,
  maxPrice: null
})

const purchaseForm = reactive({
  paymentMethod: '',
  remark: ''
})

const purchaseRules = {
  paymentMethod: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
}

// 加载套餐列表
const loadPackages = () => {
  loading.value = true
  
  let url = '/api/packages'
  const params = new URLSearchParams()
  
  if (filterForm.memberLevel) {
    url = `/api/packages/by-member-level/${filterForm.memberLevel}`
  } else if (filterForm.minPrice !== null || filterForm.maxPrice !== null) {
    url = '/api/packages/by-price-range'
    if (filterForm.minPrice !== null) params.append('minPrice', filterForm.minPrice)
    if (filterForm.maxPrice !== null) params.append('maxPrice', filterForm.maxPrice)
  }
  
  if (params.toString()) {
    url += '?' + params.toString()
  }
  
  get(url, {}, 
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

// 筛选套餐
const filterPackages = () => {
  currentPage.value = 1
  loadPackages()
}

// 重置筛选
const resetFilter = () => {
  filterForm.memberLevel = ''
  filterForm.minPrice = null
  filterForm.maxPrice = null
  currentPage.value = 1
  loadPackages()
}

// 购买套餐
const purchasePackage = (pkg) => {
  selectedPackage.value = pkg
  purchaseForm.paymentMethod = ''
  purchaseForm.remark = ''
  purchaseDialogVisible.value = true
}

// 确认购买
const confirmPurchase = () => {
  if (!purchaseForm.paymentMethod) {
    ElMessage.warning('请选择支付方式')
    return
  }
  
  purchasing.value = true
  
  // 获取当前用户信息
  get('/api/auth/user-info', {},
    (userInfo) => {
      const purchaseData = {
        packageId: selectedPackage.value.packageId,
        memberId: userInfo.memberId,
        paymentMethod: purchaseForm.paymentMethod,
        remark: purchaseForm.remark
      }
      
      console.log('发送购买请求，数据：', purchaseData)
      post('/api/package-purchases', purchaseData,
        (data) => {
          console.log('购买成功响应：', data)
          ElMessage.success('套餐购买成功')
          purchaseDialogVisible.value = false
          purchasing.value = false
        },
        (error, status) => {
          console.error('购买失败：', error, '状态码：', status)
          ElMessage.error('购买失败：' + error)
          purchasing.value = false
        }
      )
    },
    (error) => {
      purchasing.value = false
      purchaseDialogVisible.value = false
      
      // 检查是否是未登录错误
      if (error.includes('401') || error.includes('未登录')) {
        ElMessageBox.confirm(
          '您还未登录，是否前往登录页面？',
          '提示',
          {
            confirmButtonText: '去登录',
            cancelButtonText: '取消',
            type: 'warning',
          }
        ).then(() => {
          // 用户确认后跳转到登录页
          window.location.href = '/'
        }).catch(() => {
          // 用户取消，不做任何操作
        })
      } else {
        ElMessage.error('获取用户信息失败：' + error)
      }
    }
  )
}

// 查看详情
const viewDetails = (pkg) => {
  selectedPackage.value = pkg
  detailDialogVisible.value = true
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    'onSale': 'success',
    'disabled': 'danger',
    'draft': 'warning',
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
.package-list {
  padding: 24px;
  background: transparent;
}

.package-list :deep(.el-card) {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.package-list :deep(.el-card:hover) {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.card-header .el-button {
  border-radius: 12px;
  font-weight: 500;
}

.filter-section {
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.filter-section :deep(.el-form-item__label) {
  font-weight: 500;
  color: #475569;
}

.filter-section :deep(.el-input__wrapper),
.filter-section :deep(.el-select .el-input__wrapper),
.filter-section :deep(.el-input-number .el-input__wrapper) {
  border-radius: 10px;
  border: 1px solid #d1d5db;
  transition: all 0.3s ease;
}

.filter-section :deep(.el-input__wrapper:hover),
.filter-section :deep(.el-select .el-input__wrapper:hover),
.filter-section :deep(.el-input-number .el-input__wrapper:hover) {
  border-color: #4facfe;
}

.filter-section :deep(.el-button) {
  border-radius: 10px;
  font-weight: 500;
}

.package-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.package-card {
  transition: all 0.3s ease;
}

.package-card:hover {
  transform: translateY(-6px);
}

.package-item {
  min-height: 400px;
  border-radius: 16px;
  overflow: visible;
  border: none;
  background: white;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.package-item:hover {
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
}

.package-item :deep(.el-card__body) {
  padding: 24px;
  min-height: 350px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.package-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.package-header h3 {
  margin: 0;
  color: #1e293b;
  font-size: 20px;
  font-weight: 700;
}

.package-header :deep(.el-tag) {
  border-radius: 20px;
  font-weight: 500;
  padding: 6px 12px;
  border: none;
}

.package-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.package-description {
  color: #64748b;
  margin-bottom: 20px;
  line-height: 1.6;
  font-size: 14px;
  background: #f8fafc;
  padding: 12px;
  border-radius: 8px;
  border-left: 3px solid #4facfe;
}

.package-details {
  margin-bottom: 24px;
  flex: 1;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding: 8px 0;
}

.detail-item:not(:last-child) {
  border-bottom: 1px solid #f1f5f9;
}

.label {
  color: #64748b;
  font-weight: 500;
  font-size: 14px;
}

.price {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 700;
  font-size: 18px;
}

.package-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
  flex-shrink: 0;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}

.package-actions .el-button {
  flex: 1;
  border-radius: 12px;
  font-weight: 600;
  padding: 12px 16px;
  transition: all 0.3s ease;
}

.package-actions .el-button--primary {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.package-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.3);
}

.package-actions .el-button--info {
  background: linear-gradient(135deg, #64748b 0%, #475569 100%);
  border: none;
  color: white;
}

.package-actions .el-button--info:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(100, 116, 139, 0.3);
}

.package-actions .el-button:disabled {
  background: #f1f5f9;
  color: #94a3b8;
  transform: none;
  box-shadow: none;
}

.pagination {
  margin-top: 32px;
  text-align: center;
}

.pagination :deep(.el-pagination) {
  background: white;
  padding: 16px 24px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  display: inline-block;
}

.pagination :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  transition: all 0.3s ease;
}

.pagination :deep(.el-pager li:hover),
.pagination :deep(.el-pager li.is-active) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.dialog-footer {
  text-align: right;
}

.purchase-info {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.purchase-info h4 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
}

.detail-content h4 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #333;
  font-size: 18px;
}

.detail-content p {
  margin-bottom: 10px;
  line-height: 1.6;
}
</style>