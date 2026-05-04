<template>
  <div class="outbound-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>出库管理</span>
          <el-button type="primary" @click="dialogVisible = true">
            <el-icon><Plus /></el-icon>创建出库单
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="出库单号">
          <el-input v-model="searchForm.outboundNo" placeholder="请输入出库单号"></el-input>
        </el-form-item>
        <el-form-item label="出库类型">
          <el-select v-model="searchForm.outboundType" placeholder="请选择出库类型">
            <el-option label="全部" value="-1"></el-option>
            <el-option label="销售出库" value="1"></el-option>
            <el-option label="调拨出库" value="2"></el-option>
            <el-option label="退货出库" value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="outboundId" label="出库ID" width="80"></el-table-column>
        <el-table-column prop="outboundNo" label="出库单号" width="180"></el-table-column>
        <el-table-column prop="outboundType" label="出库类型">
          <template #default="scope">
            {{ getOutboundTypeText(scope.row.outboundType) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalQuantity" label="总数量" width="100"></el-table-column>
        <el-table-column prop="operator" label="操作人" width="100"></el-table-column>
        <el-table-column prop="outboundTime" label="出库时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="viewOutbound(scope.row)">
                <el-icon><View /></el-icon>查看
              </el-button>
              <el-button type="success" size="small" @click="printOutbound(scope.row)">
                <el-icon><Printer /></el-icon>打印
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

    <!-- 创建出库单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="出库类型" prop="outboundType">
          <el-select v-model="form.outboundType" placeholder="请选择出库类型">
            <el-option label="销售出库" value="1"></el-option>
            <el-option label="调拨出库" value="2"></el-option>
            <el-option label="退货出库" value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="出库备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入出库备注" type="textarea"></el-input>
        </el-form-item>
        <el-form-item label="商品列表">
          <el-table :data="form.items" style="width: 100%">
            <el-table-column label="商品名称" width="200">
              <template #default="scope">
                <el-select v-model="scope.row.goodsId" placeholder="请选择商品" @change="handleGoodsChange(scope.row, scope.$index)">
                  <el-option
                    v-for="item in goodsList"
                    :key="item.goodsId"
                    :label="item.goodsName"
                    :value="item.goodsId"
                  ></el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="100">
              <template #default="scope">
                <el-input v-model.number="scope.row.unitPrice" type="number" @change="calculateSubtotal(scope.row, scope.$index)"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="100">
              <template #default="scope">
                <el-input v-model.number="scope.row.quantity" type="number" @change="calculateSubtotal(scope.row, scope.$index)"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template #default="scope">
                ¥{{ scope.row.subtotal.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <div class="action-buttons">
                  <el-button type="danger" size="small" @click="removeItem(scope.$index)">
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" size="small" @click="addItem" style="margin-top: 10px">
            <el-icon><Plus /></el-icon>添加商品
          </el-button>
        </el-form-item>
        <el-form-item label="总金额">
          <el-input v-model="form.totalAmount" disabled>
            <template #prefix>¥</template>
          </el-input>
        </el-form-item>
        <el-form-item label="总数量">
          <el-input v-model="form.totalQuantity" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 出库单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="出库单详情"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="currentOutbound">
        <el-descriptions-item label="出库ID">{{ currentOutbound.outboundId }}</el-descriptions-item>
        <el-descriptions-item label="出库单号">{{ currentOutbound.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="出库类型">
          {{ getOutboundTypeText(currentOutbound.outboundType) }}
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOutbound.totalAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ currentOutbound.totalQuantity }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentOutbound.operator }}</el-descriptions-item>
        <el-descriptions-item label="出库时间">{{ currentOutbound.outboundTime }}</el-descriptions-item>
        <el-descriptions-item label="出库备注" :span="2">{{ currentOutbound.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>商品明细</el-divider>
      <el-table :data="currentOutbound.items" style="width: 100%">
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="unitPrice" label="单价">
          <template #default="scope">¥{{ scope.row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量"></el-table-column>
        <el-table-column prop="subtotal" label="小计">
          <template #default="scope">¥{{ scope.row.subtotal?.toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, View, Printer, Delete } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { orderAPI, goodsAPI, outboundAPI } from '../../utils/api'

export default {
  name: 'OutboundManagement',
  components: {
    Plus,
    Search,
    View,
    Printer,
    Delete
  },
  setup() {
    const dialogVisible = ref(false)
    const detailDialogVisible = ref(false)
    const dialogTitle = ref('创建出库单')
    const formRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const currentOutbound = ref(null)

    const searchForm = reactive({
      outboundNo: '',
      outboundType: '-1'
    })

    const form = reactive({
      outboundId: '',
      outboundNo: '',
      outboundType: '',
      remark: '',
      totalAmount: 0,
      totalQuantity: 0,
      items: [{
        goodsId: '',
        goodsName: '',
        unitPrice: 0,
        quantity: 1,
        subtotal: 0
      }]
    })

    const rules = {
      outboundType: [
        { required: true, message: '请选择出库类型', trigger: 'change' }
      ]
    }

    const goodsList = ref([])
    const outboundList = ref([])

    const getOutboundTypeText = (type) => {
      switch (type) {
        case 1: return '销售出库'
        case 2: return '调拨出库'
        case 3: return '退货出库'
        default: return '未知'
      }
    }

    const filteredData = computed(() => {
      return outboundList.value.filter(item => {
        const matchOutboundNo = !searchForm.outboundNo || item.outboundNo.includes(searchForm.outboundNo)
        const matchType = searchForm.outboundType === '-1' || item.outboundType === parseInt(searchForm.outboundType)
        return matchOutboundNo && matchType
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const loadOutboundList = async () => {
      try {
        const res = await orderAPI.getOutboundOrderList({
          outboundNo: searchForm.outboundNo || null,
          outboundType: searchForm.outboundType === '-1' ? null : searchForm.outboundType
        })
        outboundList.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载出库单列表失败', error)
      }
    }

    const loadGoodsList = async () => {
      try {
        const res = await goodsAPI.getList({})
        goodsList.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载商品列表失败', error)
      }
    }

    const search = () => {
      currentPage.value = 1
      loadOutboundList()
    }

    const reset = () => {
      searchForm.outboundNo = ''
      searchForm.outboundType = '-1'
      currentPage.value = 1
      loadOutboundList()
    }

    const handleSizeChange = (size) => {
      pageSize.value = size
      currentPage.value = 1
    }

    const handleCurrentChange = (current) => {
      currentPage.value = current
    }

    const addItem = () => {
      form.items.push({
        goodsId: '',
        goodsName: '',
        unitPrice: 0,
        quantity: 1,
        subtotal: 0
      })
    }

    const removeItem = (index) => {
      form.items.splice(index, 1)
      calculateTotal()
    }

    const handleGoodsChange = (item, index) => {
      const goods = goodsList.value.find(g => g.goodsId === item.goodsId)
      if (goods) {
        item.goodsName = goods.goodsName
        item.unitPrice = goods.price
      }
    }

    const calculateSubtotal = (item, index) => {
      item.subtotal = item.unitPrice * item.quantity
      calculateTotal()
    }

    const calculateTotal = () => {
      form.totalAmount = form.items.reduce((total, item) => total + item.subtotal, 0)
      form.totalQuantity = form.items.reduce((total, item) => total + item.quantity, 0)
    }

    const viewOutbound = async (row) => {
      try {
        const res = await outboundAPI.getDetail(row.outboundId)
        currentOutbound.value = res.data || res
        detailDialogVisible.value = true
      } catch (error) {
        console.error('加载出库单详情失败', error)
        ElMessage.error('加载出库单详情失败')
      }
    }

    const printOutbound = (row) => {
      ElMessage.success('出库单打印成功')
    }

    const submitForm = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            const data = {
              outboundType: form.outboundType,
              remark: form.remark,
              totalAmount: form.totalAmount,
              totalQuantity: form.totalQuantity,
              items: form.items.filter(item => item.goodsId)
            }
            if (form.outboundId) {
              await orderAPI.updateOutboundOrder({ outboundId: form.outboundId, ...data })
              ElMessage.success('编辑成功')
            } else {
              await orderAPI.createOutboundOrder(data)
              ElMessage.success('创建成功')
            }
            dialogVisible.value = false
            form.outboundId = ''
            form.outboundNo = ''
            form.outboundType = ''
            form.remark = ''
            form.totalAmount = 0
            form.totalQuantity = 0
            form.items = [{
              goodsId: '',
              goodsName: '',
              unitPrice: 0,
              quantity: 1,
              subtotal: 0
            }]
            loadOutboundList()
          } catch (error) {
            console.error('提交表单失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadOutboundList()
      loadGoodsList()
    })

    return {
      dialogVisible,
      detailDialogVisible,
      dialogTitle,
      formRef,
      currentPage,
      pageSize,
      searchForm,
      form,
      rules,
      goodsList,
      filteredData,
      paginatedData,
      currentOutbound,
      getOutboundTypeText,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      addItem,
      removeItem,
      handleGoodsChange,
      calculateSubtotal,
      viewOutbound,
      printOutbound,
      submitForm
    }
  }
}
</script>

<style scoped>
.outbound-management {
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

.action-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}
</style>