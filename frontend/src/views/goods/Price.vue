<template>
  <div class="price-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>商品价格管理</span>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.goodsName" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品条码">
          <el-input v-model="searchForm.barcode" placeholder="请输入商品条码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="barcode" label="商品条码" width="150"></el-table-column>
        <el-table-column prop="currentPrice" label="当前价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.currentPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="costPrice" label="成本价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.costPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="profitMargin" label="利润率" width="100">
          <template #default="scope">
            {{ scope.row.profitMargin }}%
          </template>
        </el-table-column>
        <el-table-column prop="lastUpdateTime" label="最后更新时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="editPrice(scope.row)">
                <el-icon><Edit /></el-icon>调价
              </el-button>
              <el-button type="info" size="small" @click="viewPriceHistory(scope.row.goodsId)">
                <el-icon><View /></el-icon>历史
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredData.length"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 调价对话框 -->
    <el-dialog
      v-model="priceDialogVisible"
      title="调整商品价格"
      width="500px"
    >
      <el-form :model="priceForm" :rules="priceRules" ref="priceFormRef">
        <el-form-item label="商品名称">
          <el-input v-model="priceForm.goodsName" disabled></el-input>
        </el-form-item>
        <el-form-item label="当前价格">
          <el-input v-model="priceForm.currentPrice" disabled></el-input>
        </el-form-item>
        <el-form-item label="新价格" prop="newPrice">
          <el-input v-model.number="priceForm.newPrice" placeholder="请输入新价格" type="number"></el-input>
        </el-form-item>
        <el-form-item label="调价原因" prop="reason">
          <el-input v-model="priceForm.reason" placeholder="请输入调价原因" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="priceDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPriceForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 价格历史对话框 -->
    <el-dialog
      v-model="historyDialogVisible"
      title="价格调整历史"
      width="600px"
    >
      <el-table :data="priceHistory" style="width: 100%">
        <el-table-column prop="priceId" label="记录ID" width="80"></el-table-column>
        <el-table-column prop="oldPrice" label="旧价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.oldPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="newPrice" label="新价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.newPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="changeAmount" label="变动金额" width="100">
          <template #default="scope">
            <span :class="scope.row.changeAmount >= 0 ? 'text-green' : 'text-red'">
              {{ scope.row.changeAmount >= 0 ? '+' : '' }}{{ scope.row.changeAmount.toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="changePercent" label="变动百分比" width="120">
          <template #default="scope">
            <span :class="scope.row.changePercent >= 0 ? 'text-green' : 'text-red'">
              {{ scope.row.changePercent >= 0 ? '+' : '' }}{{ scope.row.changePercent.toFixed(2) }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="调价原因"></el-table-column>
        <el-table-column prop="operator" label="操作人" width="100"></el-table-column>
        <el-table-column prop="changeTime" label="调整时间" width="180"></el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, Edit, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { goodsAPI } from '../../utils/api'

export default {
  name: 'PriceManagement',
  components: {
    Search,
    Edit,
    View
  },
  setup() {
    const priceDialogVisible = ref(false)
    const historyDialogVisible = ref(false)
    const priceFormRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      goodsName: '',
      barcode: ''
    })

    const priceForm = reactive({
      goodsId: '',
      goodsName: '',
      currentPrice: '',
      newPrice: '',
      reason: ''
    })

    const priceRules = {
      newPrice: [
        { required: true, message: '请输入新价格', trigger: 'blur' },
        { type: 'number', min: 0, message: '新价格必须大于等于0', trigger: 'blur' }
      ],
      reason: [
        { required: true, message: '请输入调价原因', trigger: 'blur' }
      ]
    }

    const goodsList = ref([])
    const priceHistory = ref([])

    const filteredData = computed(() => {
      return goodsList.value.filter(item => {
        const matchName = !searchForm.goodsName || item.goodsName.includes(searchForm.goodsName)
        const matchBarcode = !searchForm.barcode || item.barcode.includes(searchForm.barcode)
        return matchName && matchBarcode
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const loadGoodsList = async () => {
      try {
        const res = await goodsAPI.getList({
          goodsName: searchForm.goodsName || null,
          barcode: searchForm.barcode || null
        })
        goodsList.value = (res.data || res).map(item => ({
          ...item,
          currentPrice: item.price,
          profitMargin: item.price > 0 ? ((item.price - item.costPrice) / item.price * 100).toFixed(1) : 0
        }))
      } catch (error) {
        console.error('加载商品列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadGoodsList()
    }

    const reset = () => {
      searchForm.goodsName = ''
      searchForm.barcode = ''
      currentPage.value = 1
      loadGoodsList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const editPrice = (row) => {
      priceForm.goodsId = row.goodsId
      priceForm.goodsName = row.goodsName
      priceForm.currentPrice = row.currentPrice
      priceForm.newPrice = ''
      priceForm.reason = ''
      priceDialogVisible.value = true
    }

    const viewPriceHistory = async (goodsId) => {
      try {
        const res = await goodsAPI.getPriceHistory(goodsId)
        priceHistory.value = res.data || res
        historyDialogVisible.value = true
      } catch (error) {
        console.error('获取价格历史失败', error)
      }
    }

    const submitPriceForm = () => {
      priceFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            await goodsAPI.adjustPrice({
              goodsId: priceForm.goodsId,
              newPrice: priceForm.newPrice,
              reason: priceForm.reason
            })
            ElMessage.success('调价成功')
            priceDialogVisible.value = false
            loadGoodsList()
          } catch (error) {
            console.error('调价失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadGoodsList()
    })

    return {
      priceDialogVisible,
      historyDialogVisible,
      priceFormRef,
      currentPage,
      pageSize,
      searchForm,
      priceForm,
      priceRules,
      goodsList,
      priceHistory,
      filteredData,
      paginatedData,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      editPrice,
      viewPriceHistory,
      submitPriceForm
    }
  }
}
</script>

<style scoped>
.price-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.text-green {
  color: #67c23a;
}

.text-red {
  color: #f56c6c;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}
</style>