<template>
  <div class="inventory-query">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>库存查询</span>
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
        <el-form-item label="库存状态">
          <el-select v-model="searchForm.stockStatus" placeholder="请选择库存状态">
            <el-option label="全部" value="-1"></el-option>
            <el-option label="正常" value="1"></el-option>
            <el-option label="低于阈值" value="0"></el-option>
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
        <el-table-column prop="stock" label="库存数量" width="100"></el-table-column>
        <el-table-column prop="minStock" label="最小库存" width="100"></el-table-column>
        <el-table-column prop="stockStatus" label="库存状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.stockStatus === 1 ? 'success' : 'danger'">
              {{ scope.row.stockStatus === 1 ? '正常' : '低于阈值' }}
            </el-tag>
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
              <el-button type="primary" size="small" @click="viewDetail(scope.row)">详情</el-button>
              <el-button type="success" size="small" @click="createPurchaseOrder(scope.row)">采购</el-button>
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

    <el-dialog v-model="detailDialogVisible" title="库存详情" width="600px">
      <el-form :model="detailForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="detailForm.goodsName" disabled></el-input>
        </el-form-item>
        <el-form-item label="商品分类">
          <el-input v-model="detailForm.categoryName" disabled></el-input>
        </el-form-item>
        <el-form-item label="商品条码">
          <el-input v-model="detailForm.barcode" disabled></el-input>
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input v-model="detailForm.stock" disabled></el-input>
        </el-form-item>
        <el-form-item label="最小库存">
          <el-input v-model="detailForm.minStock" disabled></el-input>
        </el-form-item>
        <el-form-item label="商品价格">
          <el-input v-model="detailForm.price" disabled></el-input>
        </el-form-item>
        <el-form-item label="成本价格">
          <el-input v-model="detailForm.costPrice" disabled></el-input>
        </el-form-item>
        <el-form-item label="最后更新时间">
          <el-input v-model="detailForm.lastUpdateTime" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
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
  name: 'InventoryQuery',
  setup() {
    const router = useRouter()
    const detailDialogVisible = ref(false)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      goodsName: '',
      categoryId: '0',
      stockStatus: '-1'
    })

    const detailForm = reactive({
      goodsName: '',
      categoryName: '',
      barcode: '',
      stock: '',
      minStock: '',
      price: '',
      costPrice: '',
      lastUpdateTime: ''
    })

    const categories = ref([])
    const allData = ref([])

    const filteredData = computed(() => {
      return allData.value.filter(item => {
        const matchName = !searchForm.goodsName || item.goodsName.includes(searchForm.goodsName)
        const matchCategory = searchForm.categoryId === '0' || item.categoryId === parseInt(searchForm.categoryId)
        const matchStatus = searchForm.stockStatus === '-1' || item.stockStatus === parseInt(searchForm.stockStatus)
        return matchName && matchCategory && matchStatus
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

    const loadStockList = async () => {
      try {
        const params = {
          goodsName: searchForm.goodsName || null,
          categoryId: searchForm.categoryId === '0' ? null : searchForm.categoryId,
          stockStatus: searchForm.stockStatus === '-1' ? null : searchForm.stockStatus
        }
        const res = await stockAPI.getList(params)
        allData.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载库存列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadStockList()
    }

    const reset = () => {
      searchForm.goodsName = ''
      searchForm.categoryId = '0'
      searchForm.stockStatus = '-1'
      currentPage.value = 1
      loadStockList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const viewDetail = (row) => {
      detailForm.goodsName = row.goodsName
      detailForm.categoryName = row.categoryName
      detailForm.barcode = row.barcode
      detailForm.stock = row.stock
      detailForm.minStock = row.minStock
      detailForm.price = `¥${row.price.toFixed(2)}`
      detailForm.costPrice = `¥${row.costPrice.toFixed(2)}`
      detailForm.lastUpdateTime = row.lastUpdateTime
      detailDialogVisible.value = true
    }

    const createPurchaseOrder = (row) => {
      ElMessage.info('跳转到采购订单页面')
      router.push('/inventory/purchase')
    }

    onMounted(() => {
      loadCategoryList()
      loadStockList()
    })

    return {
      detailDialogVisible,
      currentPage,
      pageSize,
      searchForm,
      detailForm,
      categories,
      filteredData,
      paginatedData,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      viewDetail,
      createPurchaseOrder
    }
  }
}
</script>

<style scoped>
.inventory-query {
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

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}
</style>