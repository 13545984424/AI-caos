<template>
  <div class="inventory-alert">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>库存预警</span>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.goodsName" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择商品分类">
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="item in categories"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="categoryName" label="商品分类" width="120"></el-table-column>
        <el-table-column prop="barcode" label="商品条码" width="150"></el-table-column>
        <el-table-column prop="stock" label="当前库存" width="100"></el-table-column>
        <el-table-column prop="minStock" label="最小库存" width="100"></el-table-column>
        <el-table-column prop="deficit" label="短缺数量" width="100">
          <template #default="scope">
            <span class="text-red">{{ scope.row.deficit }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="商品价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="lastUpdateTime" label="最后更新时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="createPurchaseOrder(scope.row)">采购</el-button>
              <el-button type="success" size="small" @click="updateMinStock(scope.row)">调整阈值</el-button>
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

    <el-dialog v-model="updateDialogVisible" title="调整最小库存阈值" width="500px">
      <el-form :model="updateForm" :rules="updateRules" ref="updateFormRef">
        <el-form-item label="商品名称">
          <el-input v-model="updateForm.goodsName" disabled></el-input>
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input v-model="updateForm.stock" disabled></el-input>
        </el-form-item>
        <el-form-item label="当前最小库存" prop="currentMinStock">
          <el-input v-model.number="updateForm.currentMinStock" disabled></el-input>
        </el-form-item>
        <el-form-item label="新最小库存" prop="newMinStock">
          <el-input v-model.number="updateForm.newMinStock" placeholder="请输入新的最小库存阈值" type="number"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="updateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUpdateForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { goodsAPI, stockAPI } from '../../utils/api'
import { useRouter } from 'vue-router'

export default {
  name: 'InventoryAlert',
  setup() {
    const router = useRouter()
    const updateDialogVisible = ref(false)
    const updateFormRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      goodsName: '',
      categoryId: '0'
    })

    const updateForm = reactive({
      goodsId: '',
      goodsName: '',
      stock: '',
      currentMinStock: '',
      newMinStock: ''
    })

    const updateRules = {
      newMinStock: [
        { required: true, message: '请输入新的最小库存阈值', trigger: 'blur' },
        { type: 'number', min: 0, message: '最小库存阈值必须大于等于0', trigger: 'blur' }
      ]
    }

    const categories = ref([])
    const allData = ref([])

    const filteredData = computed(() => {
      return allData.value.filter(item => {
        const matchName = !searchForm.goodsName || item.goodsName.includes(searchForm.goodsName)
        const matchCategory = searchForm.categoryId === '0' || item.categoryId === parseInt(searchForm.categoryId)
        return matchName && matchCategory
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const loadCategoryList = async () => {
      try {
        const res = await goodsAPI.getCategoryList({})
        categories.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载分类列表失败', error)
      }
    }

    const loadAlertList = async () => {
      try {
        const res = await stockAPI.getAlertList()
        allData.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载库存预警列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadAlertList()
    }

    const reset = () => {
      searchForm.goodsName = ''
      searchForm.categoryId = '0'
      currentPage.value = 1
      loadAlertList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const createPurchaseOrder = (row) => {
      ElMessage.info('跳转到采购订单页面')
      router.push('/inventory/purchase')
    }

    const updateMinStock = (row) => {
      updateForm.goodsId = row.goodsId
      updateForm.goodsName = row.goodsName
      updateForm.stock = row.stock
      updateForm.currentMinStock = row.minStock
      updateForm.newMinStock = ''
      updateDialogVisible.value = true
    }

    const submitUpdateForm = () => {
      if (updateFormRef.value) {
        updateFormRef.value.validate(async (valid) => {
          if (valid) {
            try {
              await stockAPI.adjustStock({
                goodsId: updateForm.goodsId,
                minStock: updateForm.newMinStock
              })
              ElMessage.success('调整成功')
              updateDialogVisible.value = false
              loadAlertList()
            } catch (error) {
              console.error('调整失败', error)
            }
          }
        })
      }
    }

    onMounted(() => {
      loadCategoryList()
      loadAlertList()
    })

    return {
      updateDialogVisible,
      updateFormRef,
      currentPage,
      pageSize,
      searchForm,
      updateForm,
      updateRules,
      categories,
      filteredData,
      paginatedData,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      createPurchaseOrder,
      updateMinStock,
      submitUpdateForm
    }
  }
}
</script>

<style scoped>
.inventory-alert {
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

.text-red {
  color: #f56c6c;
  font-weight: bold;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}
</style>