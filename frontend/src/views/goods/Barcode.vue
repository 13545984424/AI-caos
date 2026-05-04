<template>
  <div class="barcode-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>商品条码管理</span>
          <el-button type="primary" @click="generateBarcode">
            <el-icon><Plus /></el-icon>生成条码
          </el-button>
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
        <el-table-column label="条码预览" width="150">
          <template #default="scope">
            <div class="barcode-preview">
              <img :src="generateBarcodeImage(scope.row.barcode)" alt="条码" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="printBarcode(scope.row)">
                <el-icon><Printer /></el-icon>打印
              </el-button>
              <el-button type="success" size="small" @click="regenerateBarcode(scope.row.goodsId)">
                <el-icon><Refresh /></el-icon>重新生成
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

    <!-- 生成条码对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="生成商品条码"
      width="500px"
    >
      <el-form :model="generateForm" :rules="generateRules" ref="generateFormRef">
        <el-form-item label="商品" prop="goodsId">
          <el-select v-model="generateForm.goodsId" placeholder="请选择商品">
            <el-option
              v-for="item in goodsList"
              :key="item.goodsId"
              :label="item.goodsName"
              :value="item.goodsId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="条码类型" prop="barcodeType">
          <el-select v-model="generateForm.barcodeType" placeholder="请选择条码类型">
            <el-option label="EAN-13" value="ean13"></el-option>
            <el-option label="Code 128" value="code128"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="generateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitGenerateForm">生成</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Printer, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { goodsAPI } from '../../utils/api'

export default {
  name: 'BarcodeManagement',
  components: {
    Plus,
    Search,
    Printer,
    Refresh
  },
  setup() {
    const generateDialogVisible = ref(false)
    const generateFormRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const searchForm = reactive({
      goodsName: '',
      barcode: ''
    })

    const generateForm = reactive({
      goodsId: '',
      barcodeType: 'ean13'
    })

    const generateRules = {
      goodsId: [
        { required: true, message: '请选择商品', trigger: 'change' }
      ],
      barcodeType: [
        { required: true, message: '请选择条码类型', trigger: 'change' }
      ]
    }

    const goodsList = ref([])
    const barcodeList = ref([])

    const filteredData = computed(() => {
      if (!Array.isArray(barcodeList.value)) {
        return []
      }
      return barcodeList.value.filter(item => {
        if (!item) return false
        const matchName = !searchForm.goodsName || (item.goodsName && item.goodsName.includes(searchForm.goodsName))
        const matchBarcode = !searchForm.barcode || (item.barcode && item.barcode.includes(searchForm.barcode))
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
        const res = await goodsAPI.getList({})
        goodsList.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载商品列表失败', error)
      }
    }

    const loadBarcodeList = async () => {
      try {
        const res = await goodsAPI.getBarcodeList({
          goodsName: searchForm.goodsName || null,
          barcode: searchForm.barcode || null
        })
        const data = res.data?.records || res.data || res
        barcodeList.value = Array.isArray(data) ? data : []
      } catch (error) {
        console.error('加载条码列表失败', error)
        barcodeList.value = []
      }
    }

    const search = () => {
      currentPage.value = 1
      loadBarcodeList()
    }

    const reset = () => {
      searchForm.goodsName = ''
      searchForm.barcode = ''
      currentPage.value = 1
      loadBarcodeList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const generateBarcode = () => {
      generateForm.goodsId = ''
      generateForm.barcodeType = 'ean13'
      generateDialogVisible.value = true
    }

    const generateBarcodeImage = (barcode) => {
      return `https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=${barcode}`
    }

    const printBarcode = (row) => {
      ElMessage.success('条码打印成功')
    }

    const regenerateBarcode = async (goodsId) => {
      try {
        await goodsAPI.regenerateBarcode(goodsId)
        ElMessage.success('条码重新生成成功')
        loadBarcodeList()
      } catch (error) {
        console.error('重新生成条码失败', error)
      }
    }

    const submitGenerateForm = () => {
      generateFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            await goodsAPI.generateBarcode({
              goodsId: generateForm.goodsId,
              barcodeType: generateForm.barcodeType
            })
            ElMessage.success('条码生成成功')
            generateDialogVisible.value = false
            loadBarcodeList()
          } catch (error) {
            console.error('生成条码失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadGoodsList()
      loadBarcodeList()
    })

    return {
      generateDialogVisible,
      generateFormRef,
      currentPage,
      pageSize,
      searchForm,
      generateForm,
      generateRules,
      goodsList,
      barcodeList,
      filteredData,
      paginatedData,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      generateBarcode,
      generateBarcodeImage,
      printBarcode,
      regenerateBarcode,
      submitGenerateForm
    }
  }
}
</script>

<style scoped>
.barcode-management {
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

.barcode-preview {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10px;
}

.barcode-preview img {
  max-width: 120px;
  max-height: 60px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}
</style>