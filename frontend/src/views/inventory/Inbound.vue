<template>
  <div class="inbound-management">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>入库管理</span>
          <el-button type="primary" @click="dialogVisible = true">
            <el-icon><Plus /></el-icon>创建入库单
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="入库单号">
          <el-input v-model="searchForm.inboundNo" placeholder="请输入入库单号"></el-input>
        </el-form-item>
        <el-form-item label="采购订单号">
          <el-input v-model="searchForm.purchaseOrderNo" placeholder="请输入采购订单号"></el-input>
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="searchForm.supplierId" placeholder="请选择供应商">
            <el-option label="全部" value="0"></el-option>
            <el-option
              v-for="item in suppliers"
              :key="item.supplierId"
              :label="item.supplierName"
              :value="item.supplierId"
            ></el-option>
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
        <el-table-column prop="inboundId" label="入库ID" width="80"></el-table-column>
        <el-table-column prop="inboundNo" label="入库单号" width="180"></el-table-column>
        <el-table-column prop="purchaseOrderNo" label="采购订单号" width="180"></el-table-column>
        <el-table-column prop="supplierName" label="供应商"></el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalQuantity" label="总数量" width="100"></el-table-column>
        <el-table-column prop="operator" label="操作人" width="100"></el-table-column>
        <el-table-column prop="inboundTime" label="入库时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" @click="viewInbound(scope.row)">
                <el-icon><View /></el-icon>查看
              </el-button>
              <el-button type="success" size="small" @click="printInbound(scope.row)">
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

    <!-- 创建入库单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item label="采购订单" prop="purchaseOrderId">
          <el-select v-model="form.purchaseOrderId" placeholder="请选择采购订单" @change="handlePurchaseOrderChange">
            <el-option
              v-for="item in purchaseOrders"
              :key="item.orderId"
              :label="item.orderNo"
              :value="item.orderId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商">
            <el-option
              v-for="item in suppliers"
              :key="item.supplierId"
              :label="item.supplierName"
              :value="item.supplierId"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="入库备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入入库备注" type="textarea"></el-input>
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

    <!-- 入库单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="入库单详情"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="currentInbound">
        <el-descriptions-item label="入库ID">{{ currentInbound.inboundId }}</el-descriptions-item>
        <el-descriptions-item label="入库单号">{{ currentInbound.inboundNo }}</el-descriptions-item>
        <el-descriptions-item label="采购订单号">{{ currentInbound.purchaseOrderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ currentInbound.supplierName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentInbound.totalAmount?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="总数量">{{ currentInbound.totalQuantity }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentInbound.operator || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入库时间">{{ currentInbound.inboundTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入库备注" :span="2">{{ currentInbound.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>商品明细</el-divider>
      <el-table :data="currentInbound.items" style="width: 100%" v-if="currentInbound.items && currentInbound.items.length > 0">
        <el-table-column prop="goodsName" label="商品名称"></el-table-column>
        <el-table-column prop="unitPrice" label="单价">
          <template #default="scope">¥{{ scope.row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量"></el-table-column>
        <el-table-column prop="subtotal" label="小计">
          <template #default="scope">¥{{ scope.row.subtotal?.toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无商品明细"></el-empty>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, View, Printer, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElEmpty } from 'element-plus'
import { orderAPI, goodsAPI, inboundAPI } from '../../utils/api'

export default {
  name: 'InboundManagement',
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
    const dialogTitle = ref('创建入库单')
    const formRef = ref(null)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const currentInbound = ref(null)

    const searchForm = reactive({
      inboundNo: '',
      purchaseOrderNo: '',
      supplierId: '0'
    })

    const form = reactive({
      inboundId: '',
      inboundNo: '',
      purchaseOrderId: '',
      purchaseOrderNo: '',
      supplierId: '',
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
      purchaseOrderId: [
        { required: true, message: '请选择采购订单', trigger: 'change' }
      ],
      supplierId: [
        { required: true, message: '请选择供应商', trigger: 'change' }
      ]
    }

    const suppliers = ref([])
    const purchaseOrders = ref([])
    const goodsList = ref([])
    const inboundList = ref([])

    const filteredData = computed(() => {
      return inboundList.value.filter(item => {
        const matchInboundNo = !searchForm.inboundNo || item.inboundNo.includes(searchForm.inboundNo)
        const matchPurchaseOrder = !searchForm.purchaseOrderNo || item.purchaseOrderNo.includes(searchForm.purchaseOrderNo)
        const matchSupplier = searchForm.supplierId === '0' || item.supplierId === parseInt(searchForm.supplierId)
        return matchInboundNo && matchPurchaseOrder && matchSupplier
      })
    })

    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredData.value.slice(start, end)
    })

    const loadInboundList = async () => {
      try {
        const res = await orderAPI.getInboundOrderList({
          inboundNo: searchForm.inboundNo || null,
          purchaseOrderNo: searchForm.purchaseOrderNo || null,
          supplierId: searchForm.supplierId === '0' ? null : searchForm.supplierId
        })
        inboundList.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载入库单列表失败', error)
      }
    }

    const loadSupplierList = async () => {
      try {
        const res = await orderAPI.getSupplierList()
        suppliers.value = res.data?.records || res.data || res
      } catch (error) {
        console.error('加载供应商列表失败', error)
      }
    }

    const loadPurchaseOrders = async () => {
      try {
        const res = await orderAPI.getPurchaseOrderList({ status: 2 })
        purchaseOrders.value = (res.data?.records || res.data || res).filter(o => o.status === 2)
      } catch (error) {
        console.error('加载采购订单列表失败', error)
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
      loadInboundList()
    }

    const reset = () => {
      searchForm.inboundNo = ''
      searchForm.purchaseOrderNo = ''
      searchForm.supplierId = '0'
      currentPage.value = 1
      loadInboundList()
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

    const handlePurchaseOrderChange = () => {
      const order = purchaseOrders.value.find(o => o.orderId === form.purchaseOrderId)
      if (order) {
        form.purchaseOrderNo = order.orderNo
      }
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

    const viewInbound = async (row) => {
      try {
        const res = await inboundAPI.getDetail(row.inboundId)
        currentInbound.value = res.data || res
        detailDialogVisible.value = true
      } catch (error) {
        console.error('加载入库单详情失败', error)
        ElMessage.error('加载入库单详情失败')
      }
    }

    const printInbound = (row) => {
      ElMessage.success('入库单打印成功')
    }

    const submitForm = () => {
      formRef.value.validate(async (valid) => {
        if (valid) {
          try {
            const data = {
              purchaseOrderId: form.purchaseOrderId,
              supplierId: form.supplierId,
              remark: form.remark,
              totalAmount: form.totalAmount,
              totalQuantity: form.totalQuantity,
              items: form.items.filter(item => item.goodsId)
            }
            if (form.inboundId) {
              await orderAPI.updateInboundOrder({ inboundId: form.inboundId, ...data })
              ElMessage.success('编辑成功')
            } else {
              await orderAPI.createInboundOrder(data)
              ElMessage.success('创建成功')
            }
            dialogVisible.value = false
            form.inboundId = ''
            form.inboundNo = ''
            form.purchaseOrderId = ''
            form.purchaseOrderNo = ''
            form.supplierId = ''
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
            loadInboundList()
          } catch (error) {
            console.error('提交表单失败', error)
          }
        }
      })
    }

    onMounted(() => {
      loadInboundList()
      loadSupplierList()
      loadPurchaseOrders()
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
      suppliers,
      purchaseOrders,
      goodsList,
      filteredData,
      paginatedData,
      currentInbound,
      search,
      reset,
      handleSizeChange,
      handleCurrentChange,
      addItem,
      removeItem,
      handlePurchaseOrderChange,
      handleGoodsChange,
      calculateSubtotal,
      viewInbound,
      printInbound,
      submitForm
    }
  }
}
</script>

<style scoped>
.inbound-management {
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